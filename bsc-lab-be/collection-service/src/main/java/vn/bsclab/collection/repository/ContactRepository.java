package vn.bsclab.collection.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.bsclab.collection.entity.Contact;

@Repository
public interface ContactRepository extends JpaRepository<Contact, UUID> {
}
