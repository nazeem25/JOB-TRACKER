package com.jobtracker.service;

import com.jobtracker.dto.request.JobApplicationRequest;
import com.jobtracker.dto.response.JobApplicationResponse;
import com.jobtracker.entity.JobApplication;
import com.jobtracker.entity.JobApplication.ApplicationStatus;
import com.jobtracker.entity.User;
import com.jobtracker.exception.AppExceptions;
import com.jobtracker.repository.JobApplicationRepository;
import com.jobtracker.repository.UserRepository;
import com.jobtracker.service.impl.JobApplicationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobApplicationServiceTest {

    @Mock private JobApplicationRepository applicationRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks private JobApplicationServiceImpl service;

    private User user;
    private JobApplication application;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L).name("Test User")
                .email("test@example.com").password("hashed")
                .role(User.Role.USER).build();

        application = JobApplication.builder()
                .id(1L).companyName("Google").jobTitle("SDE II")
                .domain("Tech").status(ApplicationStatus.APPLIED)
                .appliedDate(LocalDate.now()).user(user).build();
    }

    @Test
    @DisplayName("Create application - success")
    void createApplication_success() {
        JobApplicationRequest request = new JobApplicationRequest();
        request.setCompanyName("Google");
        request.setJobTitle("SDE II");
        request.setDomain("Tech");
        request.setAppliedDate(LocalDate.now());

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(applicationRepository.save(any())).thenReturn(application);

        JobApplicationResponse response = service.create(request, "test@example.com");

        assertThat(response).isNotNull();
        assertThat(response.getCompanyName()).isEqualTo("Google");
        verify(applicationRepository, times(1)).save(any(JobApplication.class));
    }

    @Test
    @DisplayName("Get application by ID - not found throws exception")
    void getById_notFound_throwsException() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(applicationRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L, "test@example.com"))
                .isInstanceOf(AppExceptions.ResourceNotFoundException.class)
                .hasMessageContaining("Job Application");
    }

    @Test
    @DisplayName("Update status - success")
    void updateStatus_success() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(applicationRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(application));
        when(applicationRepository.save(any())).thenReturn(application);

        JobApplicationResponse response = service.updateStatus(1L, ApplicationStatus.REJECTED, "test@example.com");

        assertThat(response).isNotNull();
        verify(applicationRepository).save(application);
    }

    @Test
    @DisplayName("Delete application - success")
    void deleteApplication_success() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(applicationRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(application));

        assertThatCode(() -> service.delete(1L, "test@example.com")).doesNotThrowAnyException();
        verify(applicationRepository).delete(application);
    }
}
