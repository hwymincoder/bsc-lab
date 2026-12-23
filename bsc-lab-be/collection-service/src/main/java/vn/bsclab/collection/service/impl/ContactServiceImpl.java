package vn.bsclab.collection.service.impl;

import java.time.Clock;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.bsclab.collection.entity.CaseFile;
import vn.bsclab.collection.entity.Contact;
import vn.bsclab.collection.enums.ReviewStatus;
import vn.bsclab.collection.exception.ApiException;
import vn.bsclab.collection.model.mapper.ContactMapper;
import vn.bsclab.collection.model.request.ContactCreateRequest;
import vn.bsclab.collection.model.response.ContactResponse;
import vn.bsclab.collection.repository.ContactRepository;
import vn.bsclab.collection.security.CurrentUser;
import vn.bsclab.collection.service.CaseFileService;
import vn.bsclab.collection.service.ContactService;
import vn.bsclab.collection.validator.ContactValidator;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContactServiceImpl implements ContactService {

    private final CaseFileService caseFileService;
    private final ContactValidator contactValidator;
    private final ContactRepository contactRepository;
    private final ContactMapper contactMapper;
    private final Clock clock;

    @Override
    @Transactional
    public ContactResponse create(String caseId, ContactCreateRequest request, CurrentUser user) {
        CaseFile caseFile = caseFileService.getInScope(caseId, user);
        if (caseFile.isClosed()) {
            throw ApiException.conflict("Hồ sơ đã kết thúc, chỉ còn xem được.");
        }
        contactValidator.validate(request);
        if (request.caseRowVersion() != caseFile.getRowVersion()) {
            throw ApiException.conflict("Hồ sơ vừa được người khác cập nhật. Hãy tải lại trước khi lưu.");
        }

        Instant now = clock.instant();
        Contact contact = contactRepository.save(Contact.builder()
                .caseId(caseFile.getCaseId())
                .contactType(request.contactType())
                .result(request.result())
                .phone(request.phone())
                .content(request.content().strip())
                .followUpAt(request.followUpAt())
                .reviewStatus(ReviewStatus.PENDING_REVIEW)
                .recordedBy(user.username())
                .recordedAt(now)
                .build());
        caseFile.markContacted(now);

        log.info("Ghi nhận liên hệ {} cho hồ sơ {} bởi {}",
                contact.getContactId(), contact.getCaseId(), user.username());
        return contactMapper.toResponse(contact);
    }
}
