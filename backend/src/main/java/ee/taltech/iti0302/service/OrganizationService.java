package ee.taltech.iti0302.service;

import java.util.List;

import org.springframework.stereotype.Service;

import ee.taltech.iti0302.controller.organization.OrganizationResponseDto;
import ee.taltech.iti0302.mapper.OrganizationMapper;
import ee.taltech.iti0302.repository.organization.Organization;
import ee.taltech.iti0302.repository.organization.OrganizationRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrganizationService {
    
    private final OrganizationRepository organizationRepository;
    private final OrganizationMapper organizationMapper;

    public OrganizationResponseDto getOrganization(Integer id) {
        Organization organization = organizationRepository.findById(id).get();

        return organizationMapper.mapToDto(organization);
    }

    public List<OrganizationResponseDto> getOrganizations() {
        List<Organization> organizations = organizationRepository.findAll();

        return organizationMapper.mapToDto(organizations);
    }

    public boolean postOrganization(OrganizationResponseDto request) {
        organizationRepository.save(organizationMapper.toEntity(request));

        return true;
    }

    public void deleteOrganization(Integer id) {
        Organization organization = organizationRepository.findById(id).get();

        organizationRepository.delete(organization);
    }

    public void updateOrganization(Integer id, OrganizationResponseDto updates) {
        Organization organization = organizationRepository.findById(id).get();
        organizationMapper.updateEntityFromDto(updates, organization);

        organizationRepository.save(organization);
    }
    
}
