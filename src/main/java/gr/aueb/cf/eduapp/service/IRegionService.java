package gr.aueb.cf.eduapp.service;

import gr.aueb.cf.eduapp.dto.RegionReadOnlyDTO;

import java.util.List;

public interface IRegionService {
    List<RegionReadOnlyDTO> findAllRegionsSortedByName();
}
