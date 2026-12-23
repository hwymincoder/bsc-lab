package vn.bsclab.collection.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static vn.bsclab.collection.support.TestData.LEAD_A;
import static vn.bsclab.collection.support.TestData.OFFICER_A;
import static vn.bsclab.collection.support.TestData.OFFICER_B;
import static vn.bsclab.collection.support.TestData.caseOfOfficerA;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import vn.bsclab.collection.exception.ApiException;
import vn.bsclab.collection.model.mapper.CaseFileMapper;
import vn.bsclab.collection.model.response.CaseFilePageResponse;
import vn.bsclab.collection.model.response.CaseFileResponse;
import vn.bsclab.collection.model.response.ErrorResponse.FieldError;
import vn.bsclab.collection.repository.CaseFileRepository;

class CaseFileServiceImplTest {

    private final CaseFileRepository repository = mock(CaseFileRepository.class);
    private final CaseFileServiceImpl service =
            new CaseFileServiceImpl(repository, Mappers.getMapper(CaseFileMapper.class));

    @Test
    @DisplayName("Trả đủ thông tin và phiên bản của hồ sơ trong phạm vi")
    void returnsACaseInScope() {
        given(repository.findById("RC-1")).willReturn(Optional.of(caseOfOfficerA().build()));

        CaseFileResponse response = service.getById("RC-1", OFFICER_A);

        assertThat(response.customerName()).isEqualTo("Nguyễn Văn A");
        assertThat(response.maxDpd()).isEqualTo(95);
        assertThat(response.rowVersion()).isEqualTo(3);
    }

    @Test
    @DisplayName("BR-01-01: hồ sơ ngoài phạm vi thì từ chối")
    void forbidsACaseOutOfScope() {
        given(repository.findById("RC-1")).willReturn(Optional.of(caseOfOfficerA().build()));

        ApiException e = catchThrowableOfType(ApiException.class, () -> service.getById("RC-1", OFFICER_B));

        assertThat(e.getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    @DisplayName("Mã hồ sơ không tồn tại thì báo không tìm thấy")
    void reportsAnUnknownCase() {
        given(repository.findById("RC-9")).willReturn(Optional.empty());

        ApiException e = catchThrowableOfType(ApiException.class, () -> service.getById("RC-9", OFFICER_A));

        assertThat(e.getStatus()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("Danh sách được lọc theo phạm vi, ký tự % và _ được tìm như chữ thường")
    void searchesWithinTheScopeOfTheUser() {
        given(repository.search(any(), anyBoolean(), any(), any(), any()))
                .willAnswer(call -> new PageImpl<>(List.of(caseOfOfficerA().build()), call.getArgument(4), 21));

        CaseFilePageResponse page = service.search("  Mẫu_01% ", 1, 20, LEAD_A);

        verify(repository).search("lanhdao.a", true, Set.of("CN001"), "%mẫu!_01!%%", PageRequest.of(1, 20));
        assertThat(page.items()).extracting(CaseFileResponse::caseId).containsExactly("RC-1");
        assertThat(page.totalItems()).isEqualTo(21);
    }

    @Test
    @DisplayName("Chỉ nhận trang từ 0 và 10, 20 hoặc 50 dòng mỗi trang")
    void rejectsUnsupportedPaging() {
        ApiException e = catchThrowableOfType(ApiException.class, () -> service.search("", -1, 15, OFFICER_A));

        assertThat(e.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(e.getErrors()).extracting(FieldError::field).containsExactly("page", "size");
        verifyNoInteractions(repository);
    }
}
