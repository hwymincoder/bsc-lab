package vn.bsclab.collection.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import vn.bsclab.collection.enums.ContactResult;
import vn.bsclab.collection.enums.ContactType;
import vn.bsclab.collection.enums.ReviewStatus;

/** Một lần liên hệ đã ghi nhận trên hồ sơ. */
@Entity
@Table(name = "contact")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Contact {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID contactId;

    private String caseId;

    @Enumerated(EnumType.STRING)
    private ContactType contactType;

    @Enumerated(EnumType.STRING)
    private ContactResult result;

    private String phone;

    private String content;

    private Instant followUpAt;

    @Enumerated(EnumType.STRING)
    private ReviewStatus reviewStatus;

    private String recordedBy;

    private Instant recordedAt;
}
