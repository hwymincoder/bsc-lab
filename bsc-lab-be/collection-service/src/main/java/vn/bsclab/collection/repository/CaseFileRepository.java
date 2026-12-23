package vn.bsclab.collection.repository;

import java.util.Collection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import vn.bsclab.collection.entity.CaseFile;

@Repository
public interface CaseFileRepository extends JpaRepository<CaseFile, String> {

    /** Điều kiện phạm vi phải khớp với {@code CurrentUser.canAccess}. */
    @Query("""
            select c from CaseFile c
            where (c.officerUsername = :username or (:unitLead = true and c.unitCode in :units))
              and (lower(c.customerName) like :pattern escape '!'
                or lower(c.cif) like :pattern escape '!'
                or lower(c.caseId) like :pattern escape '!')
            order by c.maxDpd desc, c.caseId
            """)
    Page<CaseFile> search(String username, boolean unitLead, Collection<String> units,
            String pattern, Pageable pageable);
}
