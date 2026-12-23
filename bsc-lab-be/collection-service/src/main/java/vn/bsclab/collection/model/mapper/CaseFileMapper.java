package vn.bsclab.collection.model.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;
import vn.bsclab.collection.entity.CaseFile;
import vn.bsclab.collection.model.response.CaseFileResponse;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CaseFileMapper {

    CaseFileResponse toResponse(CaseFile caseFile);
}
