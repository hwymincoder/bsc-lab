package vn.bsclab.collection.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static vn.bsclab.collection.support.TestData.CLOCK;
import static vn.bsclab.collection.support.TestData.CONTENT;
import static vn.bsclab.collection.support.TestData.NOW;
import static vn.bsclab.collection.support.TestData.OFFICER_A;
import static vn.bsclab.collection.support.TestData.OFFICER_B;
import static vn.bsclab.collection.support.TestData.caseOfOfficerA;
import static vn.bsclab.collection.support.TestData.validContact;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.http.HttpStatus;
import vn.bsclab.collection.entity.CaseFile;
import vn.bsclab.collection.enums.RecoveryStage;
import vn.bsclab.collection.enums.ReviewStatus;
import vn.bsclab.collection.exception.ApiException;
import vn.bsclab.collection.model.mapper.ContactMapper;
import vn.bsclab.collection.model.response.ContactResponse;
import vn.bsclab.collection.repository.ContactRepository;
import vn.bsclab.collection.service.CaseFileService;
import vn.bsclab.collection.validator.ContactValidator;

class ContactServiceImplTest {

    private final CaseFileService caseFileService = mock(CaseFileService.class);
    private final ContactRepository contactRepository = mock(ContactRepository.class);
    private final ContactServiceImpl service = new ContactServiceImpl(caseFileService, new ContactValidator(CLOCK),
            contactRepository, Mappers.getMapper(ContactMapper.class), CLOCK);

    @Test
    @DisplayName("Lưu liên hệ ở trạng thái chờ kiểm soát và cập nhật lần liên hệ gần nhất của hồ sơ")
    void savesTheContactAndUpdatesTheCase() {
        CaseFile caseFile = caseOfOfficerA().build();
        given(caseFileService.getInScope("RC-1", OFFICER_A)).willReturn(caseFile);
        given(contactRepository.save(any())).will(returnsFirstArg());

        ContactResponse response = service.create("RC-1", validContact(), OFFICER_A);

        assertThat(response.caseId()).isEqualTo("RC-1");
        assertThat(response.content()).isEqualTo(CONTENT);
        assertThat(response.reviewStatus()).isEqualTo(ReviewStatus.PENDING_REVIEW);
        assertThat(response.recordedBy()).isEqualTo("canbo.a");
        assertThat(response.recordedAt()).isEqualTo(NOW);
        assertThat(caseFile.getLastContactAt()).isEqualTo(NOW);
    }

    @Test
    @DisplayName("Không lưu khi hồ sơ ngoài phạm vi")
    void savesNothingWhenOutOfScope() {
        given(caseFileService.getInScope("RC-1", OFFICER_B)).willThrow(ApiException.forbidden("Ngoài phạm vi"));

        ApiException e = catchThrowableOfType(ApiException.class,
                () -> service.create("RC-1", validContact(), OFFICER_B));

        assertThat(e.getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
        verifyNoInteractions(contactRepository);
    }

    @Test
    @DisplayName("AC-16-04: hồ sơ đã bị người khác cập nhật thì báo xung đột và không ghi đè")
    void savesNothingWhenTheCaseHasChanged() {
        assertConflict(caseOfOfficerA().rowVersion(4).build());
    }

    @Test
    @DisplayName("BR-04-02: hồ sơ đã kết thúc chỉ còn xem được")
    void savesNothingWhenTheCaseIsClosed() {
        assertConflict(caseOfOfficerA().recoveryStage(RecoveryStage.CLOSED).build());
    }

    private void assertConflict(CaseFile caseFile) {
        given(caseFileService.getInScope("RC-1", OFFICER_A)).willReturn(caseFile);

        ApiException e = catchThrowableOfType(ApiException.class,
                () -> service.create("RC-1", validContact(), OFFICER_A));

        assertThat(e.getStatus()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(caseFile.getLastContactAt()).isNull();
        verifyNoInteractions(contactRepository);
    }
}
