package vn.bsclab.collection.service;

import vn.bsclab.collection.entity.CaseFile;
import vn.bsclab.collection.model.response.CaseFilePageResponse;
import vn.bsclab.collection.model.response.CaseFileResponse;
import vn.bsclab.collection.security.CurrentUser;

public interface CaseFileService {

    /** Hồ sơ trong phạm vi của người dùng, quá hạn lâu nhất xếp trước. */
    CaseFilePageResponse search(String keyword, int page, int size, CurrentUser user);

    CaseFileResponse getById(String caseId, CurrentUser user);

    /** Lấy hồ sơ để xử lý tiếp. Mọi thao tác đều đi qua đây nên quyền chỉ kiểm tra ở một chỗ (BR-01-01). */
    CaseFile getInScope(String caseId, CurrentUser user);
}
