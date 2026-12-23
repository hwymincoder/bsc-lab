package vn.bsclab.collection.enums;

import java.util.EnumSet;
import java.util.Set;

/** Kết quả tác nghiệp và loại hình được dùng kết quả đó, RSD Phụ lục A.3. */
public enum ContactResult {
    CONTACTED(EnumSet.allOf(ContactType.class)),
    NO_ANSWER(EnumSet.of(ContactType.CALL)),
    PTP_DISCUSSED(EnumSet.of(ContactType.CALL, ContactType.MEET, ContactType.FIELD_VISIT)),
    DOC_RECEIVED(EnumSet.of(ContactType.LEGAL_DOC, ContactType.LETTER)),
    MILESTONE(EnumSet.of(ContactType.LEGAL_DOC, ContactType.COLLATERAL, ContactType.FOLLOW_UP)),
    FOLLOW_UP(EnumSet.allOf(ContactType.class));

    private final Set<ContactType> contactTypes;

    ContactResult(Set<ContactType> contactTypes) {
        this.contactTypes = contactTypes;
    }

    public boolean appliesTo(ContactType contactType) {
        return contactTypes.contains(contactType);
    }
}
