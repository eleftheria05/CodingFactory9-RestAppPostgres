package gr.aueb.cf.eduapp.service;

import gr.aueb.cf.eduapp.dto.RegionReadOnlyDTO;
import gr.aueb.cf.eduapp.mapper.Mapper;
import gr.aueb.cf.eduapp.repository.RegionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class RegionServiceImpl implements IRegionService {

    private final RegionRepository regionRepository;
    public final Mapper mapper;


    @Override
    public List<RegionReadOnlyDTO> findAllRegionsSortedByName() {
        return regionRepository.findAllByOrderByNameAsc()
                .stream()
                .map(mapper::mapToRegionReadOnlyDTO)
                .toList();
    }
}
