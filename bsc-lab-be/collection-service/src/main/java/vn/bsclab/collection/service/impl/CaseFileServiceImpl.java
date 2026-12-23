package vn.bsclab.collection.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.bsclab.collection.entity.CaseFile;
import vn.bsclab.collection.exception.ApiException;
import vn.bsclab.collection.model.mapper.CaseFileMapper;
import vn.bsclab.collection.model.response.CaseFilePageResponse;
import vn.bsclab.collection.model.response.CaseFileResponse;
import vn.bsclab.collection.model.response.ErrorResponse.FieldError;
import vn.bsclab.collection.repository.CaseFileRepository;
import vn.bsclab.collection.security.CurrentUser;
import vn.bsclab.collection.service.CaseFileService;

@Slf4j
@Service
@RequiredArgsConstructor
public class CaseFileServiceImpl implements CaseFileService {

    private static final Set<Integer> PAGE_SIZES = Set.of(10, 20, 50);

    private final CaseFileRepository caseFileRepository;
    private final CaseFileMapper caseFileMapper;

    @Override
    @Transactional(readOnly = true)
    public CaseFilePageResponse search(String keyword, int page, int size, CurrentUser user) {
        checkPaging(page, size);
        Page<CaseFile> found = caseFileRepository.search(user.username(), user.unitLead(), user.units(),
                toLikePattern(keyword), PageRequest.of(page, size));
        return new CaseFilePageResponse(
                found.map(caseFileMapper::toResponse).getContent(), page, size, found.getTotalElements());
    }

    @Override
    @Transactional(readOnly = true)
    public CaseFileResponse getById(String caseId, CurrentUser user) {
        CaseFile caseFile = getInScope(caseId, user);
        log.info("Mở hồ sơ {} bởi {}", caseFile.getCaseId(), user.username());
        return caseFileMapper.toResponse(caseFile);
    }

    @Override
    @Transactional(readOnly = true)
    public CaseFile getInScope(String caseId, CurrentUser user) {
        CaseFile caseFile = caseFileRepository.findById(caseId)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy hồ sơ."));
        if (!user.canAccess(caseFile.getOfficerUsername(), caseFile.getUnitCode())) {
            log.warn("Từ chối {} truy cập hồ sơ {}", user.username(), caseFile.getCaseId());
            throw ApiException.forbidden("Bạn không có quyền truy cập hồ sơ này.");
        }
        return caseFile;
    }

    private static void checkPaging(int page, int size) {
        List<FieldError> errors = new ArrayList<>();
        if (page < 0) {
            errors.add(new FieldError("page", "Trang phải từ 0 trở lên."));
        }
        if (!PAGE_SIZES.contains(size)) {
            errors.add(new FieldError("size", "Số dòng mỗi trang chỉ nhận 10, 20 hoặc 50."));
        }
        if (!errors.isEmpty()) {
            throw ApiException.invalid(errors);
        }
    }

    /** Dấu % và _ người dùng gõ vào được tìm như ký tự thường. */
    private static String toLikePattern(String keyword) {
        String escaped = keyword.strip().toLowerCase(Locale.ROOT)
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
        return "%" + escaped + "%";
    }
}
