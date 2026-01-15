package ee.taltech.iti0302.unit;

import ee.taltech.iti0302.config.AuthenticationCheck;
import ee.taltech.iti0302.config.LoginResponse;
import ee.taltech.iti0302.controller.organization.*;
import ee.taltech.iti0302.exception.EntityExistsException;
import ee.taltech.iti0302.exception.WrongLoginCredentialsException;
import ee.taltech.iti0302.mapper.OrganizationMapper;
import ee.taltech.iti0302.repository.organization.Organization;
import ee.taltech.iti0302.repository.organization.OrganizationRepository;
import ee.taltech.iti0302.service.OrganizationService;
import io.jsonwebtoken.security.Keys;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import javax.crypto.SecretKey;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class OrganizationServiceTest {

    @Mock
    private OrganizationRepository organizationRepository;

    @Mock
    private OrganizationMapper organizationMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationCheck authenticationCheck;

    @InjectMocks
    private OrganizationService organizationService;

    @BeforeEach
    void setUp() {
        SecretKey key = Keys.hmacShaKeyFor(
                "this-is-a-very-secure-test-key-with-32-bytes!".getBytes()
        );

        organizationService = new OrganizationService(
                organizationRepository,
                organizationMapper,
                passwordEncoder,
                authenticationCheck,
                key
        );
    }

    /* -----------------------------------------
       getOrganization
     ----------------------------------------- */

    @Test
    void getOrganizationSuccess() {
        // given
        Organization organization = Organization.builder()
                .id(1)
                .name("Org")
                .address("Tallinn")
                .build();

        OrganizationResponseDto dto = OrganizationResponseDto.builder()
                .id(1)
                .name("Org")
                .address("Tallinn")
                .build();

        given(organizationRepository.findById(1))
                .willReturn(Optional.of(organization));
        given(organizationMapper.mapToDto(organization))
                .willReturn(dto);

        // when
        OrganizationResponseDto result =
                organizationService.getOrganization(1);

        // then
        assertEquals(dto, result);
    }

    @Test
    void getOrganizationNotFound() {
        // given
        given(organizationRepository.findById(1))
                .willReturn(Optional.empty());

        // then
        assertThrows(EntityNotFoundException.class,
                () -> organizationService.getOrganization(1));
    }

    /* -----------------------------------------
       getOrganizations
     ----------------------------------------- */

    @Test
    void getOrganizationsSuccess() {
        // given
        Organization organization = Organization.builder().id(1).build();
        OrganizationResponseDto dto = OrganizationResponseDto.builder().id(1).build();

        given(organizationRepository.findAll())
                .willReturn(List.of(organization));
        given(organizationMapper.mapToDto(List.of(organization)))
                .willReturn(List.of(dto));

        // when
        List<OrganizationResponseDto> result =
                organizationService.getOrganizations();

        // then
        assertEquals(1, result.size());
        assertEquals(dto, result.get(0));
    }

    /* -----------------------------------------
       createOrganization
     ----------------------------------------- */

    @Test
    void createOrganizationSuccess() {
        // given
        CreateOrganizationRequest request = new CreateOrganizationRequest();
        request.setPassword("pw");

        Organization organization = Organization.builder()
                .name("Org")
                .password("pw")
                .build();

        given(organizationMapper.toEntity(request))
                .willReturn(organization);
        given(organizationRepository.findByName("Org"))
                .willReturn(Optional.empty());
        given(passwordEncoder.encode("pw"))
                .willReturn("encoded");

        // when
        boolean result =
                organizationService.createOrganization(request);

        // then
        assertTrue(result);
        assertEquals("encoded", organization.getPassword());
        verify(organizationRepository).save(organization);
    }

    @Test
    void createOrganizationNameExists() {
        // given
        CreateOrganizationRequest request = new CreateOrganizationRequest();

        Organization organization = Organization.builder()
                .name("Org")
                .build();

        given(organizationMapper.toEntity(request))
                .willReturn(organization);
        given(organizationRepository.findByName("Org"))
                .willReturn(Optional.of(organization));

        // then
        assertThrows(EntityExistsException.class,
                () -> organizationService.createOrganization(request));
    }

    /* -----------------------------------------
       deleteOrganization
     ----------------------------------------- */

    @Test
    void deleteOrganizationSuccess() {
        // given
        Organization organization = Organization.builder().id(1).build();

        given(organizationRepository.findById(1))
                .willReturn(Optional.of(organization));

        // when
        organizationService.deleteOrganization(1);

        // then
        verify(authenticationCheck)
                .checkAuthenticationForOrganizationEndpoints(1);
        verify(organizationRepository)
                .delete(organization);
    }

    /* -----------------------------------------
       updateOrganization
     ----------------------------------------- */

    @Test
    void updateOrganizationWithPassword() {
        // given
        Organization organization = Organization.builder().id(1).build();

        OrganizationUpdateDto dto = new OrganizationUpdateDto();
        dto.setPassword("newPassword");

        given(organizationRepository.findById(1))
                .willReturn(Optional.of(organization));
        given(passwordEncoder.encode("newPassword"))
                .willReturn("encoded");

        // when
        organizationService.updateOrganization(1, dto);

        // then
        verify(authenticationCheck)
                .checkAuthenticationForOrganizationEndpoints(1);
        verify(organizationMapper)
                .updateEntityFromDto(dto, organization);
        verify(organizationRepository)
                .save(organization);
        assertEquals("encoded", organization.getPassword());
    }

    /* -----------------------------------------
       login
     ----------------------------------------- */

    @Test
    void loginSuccess() {
        // given
        Organization organization = Organization.builder()
                .id(1)
                .name("Org")
                .password("encoded")
                .build();

        OrganizationLoginRequest request = new OrganizationLoginRequest();
        request.setName("Org");
        request.setPassword("pw");

        given(organizationRepository.findByName("Org"))
                .willReturn(Optional.of(organization));
        given(passwordEncoder.matches("pw", "encoded"))
                .willReturn(true);

        // when
        LoginResponse response =
                organizationService.login(request);

        // then
        assertNotNull(response.getToken());
    }

    @Test
    void loginWrongPassword() {
        // given
        Organization organization = Organization.builder()
                .password("encoded")
                .build();

        OrganizationLoginRequest request = new OrganizationLoginRequest();
        request.setName("Org");
        request.setPassword("wrong");

        given(organizationRepository.findByName("Org"))
                .willReturn(Optional.of(organization));
        given(passwordEncoder.matches(any(), any()))
                .willReturn(false);

        // then
        assertThrows(WrongLoginCredentialsException.class,
                () -> organizationService.login(request));
    }
}
