import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.FileOutputStream;
import java.io.FileDescriptor;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Chạy unit test của collection-service khi Kiro làm xong một lượt (hook unit-test.json).
 *
 * <p>Test hỏng thì in {"decision": "block", "reason": ...}: Kiro nhận phần lỗi và làm tiếp thay vì dừng.
 * Mã Java không đổi từ lần chạy trước thì bỏ qua, nên các lượt chỉ hỏi đáp không phải chờ.
 */
public class RunUnitTests {

    private static final Path SERVICE = Path.of("collection-service");
    /** Giờ sửa file là lúc chạy gần nhất, nội dung là số lần hỏng liên tiếp. */
    private static final Path LAST_RUN = SERVICE.resolve("target/unit-test-hook.txt");
    private static final int MAX_ATTEMPTS = 3;
    /** Kiro cắt phần dài hơn 4.000 ký tự. */
    private static final int MAX_LENGTH = 3_500;
    private static final Pattern FAILED_TESTS =
            Pattern.compile("\\[ERROR] (Failures|Errors):.*?(?=\\[ERROR] Tests run:)", Pattern.DOTALL);

    public static void main(String[] args) throws Exception {
        FileTime startedAt = FileTime.fromMillis(System.currentTimeMillis());
        if (!changedSinceLastRun()) {
            return;
        }
        Process maven = startTests();
        String output = new String(maven.getInputStream().readAllBytes(), UTF_8);
        boolean passed = maven.waitFor() == 0;

        int failures = passed ? 0 : previousFailures() + 1;
        Files.createDirectories(LAST_RUN.getParent());
        Files.writeString(LAST_RUN, String.valueOf(failures));
        Files.setLastModifiedTime(LAST_RUN, startedAt);
        if (!passed) {
            keepWorking(instruction(output, failures) + "\n\n" + summary(output));
        }
    }

    private static boolean changedSinceLastRun() throws IOException {
        if (!Files.exists(LAST_RUN)) {
            return true;
        }
        FileTime lastRun = Files.getLastModifiedTime(LAST_RUN);
        try (Stream<Path> files = Stream.concat(
                Files.walk(SERVICE.resolve("src")), Stream.of(SERVICE.resolve("pom.xml")))) {
            for (Path file : (Iterable<Path>) files::iterator) {
                if (Files.getLastModifiedTime(file).compareTo(lastRun) > 0) {
                    return true;
                }
            }
        }
        return false;
    }

    private static Process startTests() throws IOException {
        List<String> maven = System.getProperty("os.name").startsWith("Windows")
                ? List.of(SERVICE.resolve("mvnw.cmd").toAbsolutePath().toString())
                : List.of("sh", "mvnw");
        ProcessBuilder builder = new ProcessBuilder(
                Stream.concat(maven.stream(), Stream.of("-q", "-B", "test")).toList())
                .directory(SERVICE.toFile())
                .redirectErrorStream(true);
        builder.environment().merge("MAVEN_OPTS", "-Dstdout.encoding=UTF-8", (old, utf8) -> old + " " + utf8);
        Process process = builder.start();
        process.getOutputStream().close();
        return process;
    }

    private static int previousFailures() throws IOException {
        return Files.exists(LAST_RUN) ? Integer.parseInt(Files.readString(LAST_RUN).strip()) : 0;
    }

    private static String instruction(String output, int failures) {
        if (output.contains("release version") && output.contains("not supported")) {
            return "Chưa chạy được unit test vì JAVA_HOME không trỏ tới JDK 25. Đừng sửa pom.xml."
                    + " Hãy báo người dùng đặt JAVA_HOME tới JDK 25 rồi mở lại Kiro.";
        }
        if (failures >= MAX_ATTEMPTS) {
            return "Unit test vẫn hỏng sau " + failures + " lượt sửa. Đừng sửa thêm,"
                    + " hãy tóm tắt lỗi và nguyên nhân bạn nghĩ tới để người dùng quyết định.";
        }
        return "Unit test của collection-service đang hỏng. Hãy tìm nguyên nhân và sửa mã."
                + " Chỉ sửa test khi yêu cầu nghiệp vụ đã đổi, không xóa hay bỏ qua test.";
    }

    /** Chỉ giữ phần cần để sửa: các test hỏng, nếu không có thì là lỗi biên dịch. */
    private static String summary(String output) {
        String failedTests = FAILED_TESTS.matcher(output).results()
                .map(result -> result.group().strip())
                .collect(Collectors.joining("\n"));
        String text = failedTests.isEmpty()
                ? output.lines()
                        .takeWhile(line -> !line.startsWith("[ERROR] To see the full stack trace"))
                        .filter(line -> line.startsWith("[ERROR] ") && !line.substring(8).isBlank())
                        .distinct()
                        .collect(Collectors.joining("\n"))
                : failedTests;
        return text.length() > MAX_LENGTH ? text.substring(0, MAX_LENGTH) + "\n..." : text;
    }

    private static void keepWorking(String reason) throws IOException {
        String json = "{\"decision\": \"block\", \"reason\": \"" + escape(reason) + "\"}";
        try (FileOutputStream out = new FileOutputStream(FileDescriptor.out)) {
            out.write(json.getBytes(UTF_8));
        }
    }

    private static String escape(String text) {
        return Pattern.compile("[\"\\\\\\x00-\\x1f]").matcher(text)
                .replaceAll(match -> Matcher.quoteReplacement("\\u%04x".formatted((int) match.group().charAt(0))));
    }
}
