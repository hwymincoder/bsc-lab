package vn.bsclab.collection.model.response;

import java.time.Instant;
import java.util.UUID;
import vn.bsclab.collection.enums.ContactResult;
import vn.bsclab.collection.enums.ContactType;
import vn.bsclab.collection.enums.ReviewStatus;

public record ContactResponse(
        UUID contactId,
        String caseId,
        ContactType contactType,
        ContactResult result,
        String phone,
        String content,
        Instant followUpAt,
        ReviewStatus reviewStatus,
        String recordedBy,
        Instant recordedAt) {
}
