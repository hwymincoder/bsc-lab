package vn.bsclab.collection.model.request;

import java.time.Instant;
import vn.bsclab.collection.enums.ContactResult;
import vn.bsclab.collection.enums.ContactType;

public record ContactCreateRequest(
        ContactType contactType,
        ContactResult result,
        String phone,
        String content,
        Instant followUpAt,
        Long caseRowVersion) {
}
