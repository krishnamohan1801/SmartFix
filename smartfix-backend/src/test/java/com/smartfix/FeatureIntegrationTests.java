package com.smartfix;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpHeaders;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.smartfix.entity.Complaint;
import com.smartfix.entity.Assignment;
import com.smartfix.entity.ComplaintHistory;
import com.smartfix.entity.Department;
import com.smartfix.entity.Feedback;
import com.smartfix.entity.PasswordResetToken;
import com.smartfix.entity.User;
import com.smartfix.repository.DepartmentRepository;
import com.smartfix.repository.PasswordResetTokenRepository;
import com.smartfix.repository.ComplaintRepository;
import com.smartfix.repository.AssignmentRepository;
import com.smartfix.repository.ComplaintHistoryRepository;
import com.smartfix.repository.FeedbackRepository;
import com.smartfix.repository.UserRepository;
import com.smartfix.security.JwtService;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FeatureIntegrationTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private PasswordResetTokenRepository tokenRepository;
    @Autowired private ComplaintRepository complaintRepository;
    @Autowired private AssignmentRepository assignmentRepository;
    @Autowired private ComplaintHistoryRepository complaintHistoryRepository;
    @Autowired private FeedbackRepository feedbackRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtService jwtService;
    @Autowired private JavaMailSender mailSender;

    private Department department;
    private User admin;
    private User staff;
    private User student;
    private String adminToken;
    private String staffToken;
    private String studentToken;

    @BeforeEach
    void setUp() {
        feedbackRepository.deleteAll();
        complaintHistoryRepository.deleteAll();
        assignmentRepository.deleteAll();
        complaintRepository.deleteAll();
        tokenRepository.deleteAll();
        userRepository.deleteAll();
        departmentRepository.deleteAll();

        department = new Department();
        department.setName("Electrical");
        department.setDescription("Electrical maintenance");
        department.setActive(true);
        department = departmentRepository.saveAndFlush(department);

        admin = saveUser("admin@smartfix.test", "ADMIN", true);
        staff = saveUser("staff@smartfix.test", "STAFF", true);
        staff.setDepartment(department);
        staff = userRepository.saveAndFlush(staff);
        student = saveUser("student@smartfix.test", "STUDENT", true);
        adminToken = jwtService.generateToken(admin);
        staffToken = jwtService.generateToken(staff);
        studentToken = jwtService.generateToken(student);
        reset(mailSender);
    }

    @Test
    void createsComplaintWithSelectedDepartment() throws Exception {
        mockMvc.perform(post("/api/complaints")
                        .header(HttpHeaders.AUTHORIZATION, bearer(studentToken))
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"title":"Broken projector","description":"No display",
                                 "location":"Room 204","departmentId":%d}
                                """.formatted(department.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Broken projector"))
                .andExpect(jsonPath("$.department.id").value(department.getId()));

        Complaint saved = complaintRepository.findAll().get(0);
        assertEquals(department.getId(), saved.getDepartment().getId());
        assertEquals("SUBMITTED", saved.getStatus());
    }

    @Test
    void rejectsComplaintWithoutDepartment() throws Exception {
        mockMvc.perform(post("/api/complaints")
                        .header(HttpHeaders.AUTHORIZATION, bearer(studentToken))
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"title":"Broken projector","description":"No display",
                                 "location":"Room 204"}
                                """))
                .andExpect(status().isBadRequest());

        assertEquals(0, complaintRepository.count());
    }

    @Test
    void adminResponsesMaskStudentIdentityWithoutHidingStaffOrAdminIdentity() throws Exception {
        student.setName("Private Student Name");
        student.setEmail("private.student@smartfix.test");
        student = userRepository.saveAndFlush(student);

        Complaint complaint = new Complaint();
        complaint.setTitle("Broken projector");
        complaint.setDescription("The projector is not working");
        complaint.setLocation("Room 204");
        complaint.setPriority("MEDIUM");
        complaint.setStatus("RESOLVED");
        complaint.setCreatedBy(student);
        complaint.setDepartment(department);
        complaint.setCreatedAt(LocalDateTime.now());
        complaint.setResolvedAt(LocalDateTime.now());
        complaint = saveComplaint(complaint);

        Assignment existingAssignment = new Assignment();
        existingAssignment.setComplaint(complaint);
        existingAssignment.setStaff(staff);
        existingAssignment.setAssignedBy(admin);
        existingAssignment.setAssignedAt(LocalDateTime.now());
        assignmentRepository.saveAndFlush(existingAssignment);

        ComplaintHistory history = new ComplaintHistory();
        history.setComplaint(complaint);
        history.setOldStatus("IN_PROGRESS");
        history.setNewStatus("RESOLVED");
        history.setChangedBy(student);
        history.setRemarks("Repair completed");
        history.setChangedAt(LocalDateTime.now());
        complaintHistoryRepository.saveAndFlush(history);

        Feedback feedback = new Feedback();
        feedback.setComplaint(complaint);
        feedback.setUser(student);
        feedback.setRating(5);
        feedback.setComment("Fixed");
        feedback.setSatisfied(true);
        feedback.setCreatedAt(LocalDateTime.now());
        feedbackRepository.saveAndFlush(feedback);

        String usersBody = mockMvc.perform(get("/api/admin/dashboard/users")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + student.getId() + ")].name",
                        hasItem("XXXXXXXXX")))
                .andExpect(jsonPath("$[?(@.id == " + student.getId() + ")].email",
                        hasItem("XXXXXXXX")))
                .andExpect(jsonPath("$[?(@.id == " + student.getId() + ")].role",
                        hasItem("STUDENT")))
                .andExpect(jsonPath("$[?(@.id == " + student.getId() + ")].active",
                        hasItem(true)))
                .andReturn().getResponse().getContentAsString();
        assertFalse(usersBody.contains("Private Student Name"));
        assertFalse(usersBody.contains("private.student@smartfix.test"));
        assertTrue(usersBody.contains("STAFF User"));
        assertTrue(usersBody.contains("staff@smartfix.test"));
        assertTrue(usersBody.contains("ADMIN User"));
        assertTrue(usersBody.contains("admin@smartfix.test"));

        String listBody = mockMvc.perform(get("/api/complaints")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + complaint.getId() + ")].createdBy.name",
                        hasItem("XXXXXXXXX")))
                .andExpect(jsonPath("$[?(@.id == " + complaint.getId() + ")].createdBy.email",
                        hasItem("XXXXXXXX")))
                .andExpect(jsonPath("$[?(@.id == " + complaint.getId() + ")].createdBy.id",
                        hasItem(student.getId())))
                .andReturn().getResponse().getContentAsString();
        assertFalse(listBody.contains("Private Student Name"));
        assertFalse(listBody.contains("private.student@smartfix.test"));

        String detailsBody = mockMvc.perform(get("/api/complaints/{id}", complaint.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Broken projector"))
                .andExpect(jsonPath("$.createdBy.name").value("XXXXXXXXX"))
                .andExpect(jsonPath("$.createdBy.email").value("XXXXXXXX"))
                .andReturn().getResponse().getContentAsString();
        assertFalse(detailsBody.contains("Private Student Name"));
        assertFalse(detailsBody.contains("private.student@smartfix.test"));

        String historyBody = mockMvc.perform(get("/api/complaints/{id}/history", complaint.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].changedBy.name").value("XXXXXXXXX"))
                .andExpect(jsonPath("$[0].changedBy.email").value("XXXXXXXX"))
                .andExpect(jsonPath("$[0].complaint").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        assertFalse(historyBody.contains("Private Student Name"));
        assertFalse(historyBody.contains("private.student@smartfix.test"));

        String feedbackBody = mockMvc.perform(get("/api/complaints/{id}/feedback", complaint.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rating").value(5))
                .andExpect(jsonPath("$.user").doesNotExist())
                .andExpect(jsonPath("$.complaint").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        assertFalse(feedbackBody.contains("Private Student Name"));
        assertFalse(feedbackBody.contains("private.student@smartfix.test"));

        String assignmentsBody = mockMvc.perform(get("/api/admin/dashboard/assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertFalse(assignmentsBody.contains("Private Student Name"));
        assertFalse(assignmentsBody.contains("private.student@smartfix.test"));

        Complaint unassigned = new Complaint();
        unassigned.setTitle("Broken light");
        unassigned.setDescription("The light is not working");
        unassigned.setLocation("Room 105");
        unassigned.setPriority("MEDIUM");
        unassigned.setStatus("SUBMITTED");
        unassigned.setCreatedBy(student);
        unassigned.setDepartment(department);
        unassigned.setCreatedAt(LocalDateTime.now());
        unassigned = saveComplaint(unassigned);
        mockMvc.perform(post("/api/assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"complaintId":%d,"staffId":%d}
                                """.formatted(unassigned.getId(), staff.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.complaintId").value(unassigned.getId()))
                .andExpect(jsonPath("$.createdBy").doesNotExist())
                .andExpect(jsonPath("$.complaint").doesNotExist());

        mockMvc.perform(get("/api/profile")
                        .header(HttpHeaders.AUTHORIZATION, bearer(studentToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Private Student Name"))
                .andExpect(jsonPath("$.email").value("private.student@smartfix.test"));

        mockMvc.perform(get("/api/complaints/{id}", complaint.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(staffToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.createdBy.name").value("Private Student Name"))
                .andExpect(jsonPath("$.createdBy.email").value("private.student@smartfix.test"))
                .andExpect(jsonPath("$.createdBy.active").doesNotExist());

        mockMvc.perform(get("/api/assignments/assigned-to-me")
                        .header(HttpHeaders.AUTHORIZATION, bearer(staffToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].createdBy.name").value("Private Student Name"))
                .andExpect(jsonPath("$[0].createdBy.email").value("private.student@smartfix.test"))
                .andExpect(jsonPath("$[0].createdBy.active").doesNotExist());

        mockMvc.perform(get("/api/complaints/{id}/history", complaint.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(staffToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].changedBy.name").value("Private Student Name"))
                .andExpect(jsonPath("$[0].changedBy.email").value("private.student@smartfix.test"))
                .andExpect(jsonPath("$[0].complaint").doesNotExist());

        mockMvc.perform(get("/api/complaints/{id}/feedback", complaint.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(staffToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rating").value(5))
                .andExpect(jsonPath("$.user").doesNotExist())
                .andExpect(jsonPath("$.complaint").doesNotExist());

        mockMvc.perform(patch("/api/admin/dashboard/users/{id}/status", student.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(APPLICATION_JSON)
                        .content("{\"active\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("XXXXXXXXX"))
                .andExpect(jsonPath("$.email").value("XXXXXXXX"))
                .andExpect(jsonPath("$.active").value(true));

        mockMvc.perform(patch("/api/complaints/{id}/priority", complaint.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(APPLICATION_JSON)
                        .content("{\"priority\":\"HIGH\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.createdBy.name").value("XXXXXXXXX"))
                .andExpect(jsonPath("$.createdBy.email").value("XXXXXXXX"));

        mockMvc.perform(patch("/api/complaints/{id}/close", complaint.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"))
                .andExpect(jsonPath("$.createdBy.name").value("XXXXXXXXX"))
                .andExpect(jsonPath("$.createdBy.email").value("XXXXXXXX"));
    }

    @Test
    void listsStaffWithSearchAndDepartmentFilter() throws Exception {
        mockMvc.perform(get("/api/admin/staff")
                        .param("search", "STAFF@SMARTFIX")
                        .param("departmentId", department.getId().toString())
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].email").value("staff@smartfix.test"))
                .andExpect(jsonPath("$[0].departmentName").value("Electrical"));
    }

    @Test
    void createsStaffWithBcryptAndDepartment() throws Exception {
        mockMvc.perform(post("/api/admin/staff")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"name":"New Staff","email":"new@smartfix.test",
                                 "password":"StrongPass1","confirmPassword":"StrongPass1",
                                 "departmentId":%d}
                                """.formatted(department.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("STAFF"))
                .andExpect(jsonPath("$.active").value(true));

        User created = userRepository.findByEmail("new@smartfix.test").orElseThrow();
        assertEquals("STAFF", created.getRole());
        assertTrue(created.getActive());
        assertTrue(created.getPassword().startsWith("$2"));
        assertTrue(passwordEncoder.matches("StrongPass1", created.getPassword()));
        assertEquals(department.getId(), created.getDepartment().getId());
    }

    @Test
    void rejectsDuplicateEmailInvalidDepartmentAndMissingFields() throws Exception {
        String duplicate = """
                {"name":"Duplicate","email":"staff@smartfix.test","password":"StrongPass1",
                 "confirmPassword":"StrongPass1","departmentId":%d}
                """.formatted(department.getId());
        mockMvc.perform(post("/api/admin/staff").header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(APPLICATION_JSON).content(duplicate))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/admin/staff").header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"name":"Invalid","email":"invalid@smartfix.test",
                                 "password":"StrongPass1","confirmPassword":"StrongPass1","departmentId":99999}
                                """))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/admin/staff").header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void editsStaffWithoutChangingRole() throws Exception {
        User otherStaff = saveUser("other@smartfix.test", "STAFF", true);
        otherStaff.setDepartment(department);
        userRepository.saveAndFlush(otherStaff);
        mockMvc.perform(put("/api/admin/staff/{id}", staff.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"name":"Updated Staff","email":"other@smartfix.test","departmentId":%d}
                                """.formatted(department.getId())))
                .andExpect(status().isConflict());

        mockMvc.perform(put("/api/admin/staff/{id}", staff.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"name":"Updated Staff","email":"updated@smartfix.test","departmentId":%d}
                                """.formatted(department.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Staff"))
                .andExpect(jsonPath("$.role").value("STAFF"));

        User updated = userRepository.findById(staff.getId()).orElseThrow();
        assertEquals("STAFF", updated.getRole());
        assertEquals("updated@smartfix.test", updated.getEmail());
    }

    @Test
    void publicRegistrationAlwaysCreatesStudentEvenWhenRoleIsSubmitted() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"name":"Public Student","email":"public@smartfix.test",
                                 "password":"StrongPass1","role":"ADMIN"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("STUDENT"));

        User registered = userRepository.findByEmailIgnoreCase("public@smartfix.test").orElseThrow();
        assertEquals("STUDENT", registered.getRole());
    }

    @Test
    void adminCanCreateAdminButStaffAndStudentCannot() throws Exception {
        mockMvc.perform(post("/api/admin/admins")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"name":"Second Admin","email":"second-admin@smartfix.test",
                                 "password":"StrongPass1","confirmPassword":"StrongPass1"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("ADMIN"));

        mockMvc.perform(post("/api/admin/admins")
                        .header(HttpHeaders.AUTHORIZATION, bearer(staffToken))
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"name":"Forbidden Admin","email":"forbidden-admin@smartfix.test",
                                 "password":"StrongPass1","confirmPassword":"StrongPass1"}
                                """))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/admin/admins")
                        .header(HttpHeaders.AUTHORIZATION, bearer(studentToken))
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"name":"Forbidden Student","email":"forbidden-student-admin@smartfix.test",
                                 "password":"StrongPass1","confirmPassword":"StrongPass1"}
                                """))
                .andExpect(status().isForbidden());

        for (String token : new String[]{staffToken, studentToken}) {
            mockMvc.perform(post("/api/admin/staff")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                            .contentType(APPLICATION_JSON)
                            .content("""
                                    {"name":"Forbidden Staff","email":"forbidden-staff@smartfix.test",
                                     "password":"StrongPass1","confirmPassword":"StrongPass1",
                                     "departmentId":%d}
                                    """.formatted(department.getId())))
                    .andExpect(status().isForbidden());
        }
    }

    @Test
    void profileEmailAndPasswordUseAuthenticatedUserAndPreserveUserId() throws Exception {
        String originalEmail = student.getEmail();
        mockMvc.perform(patch("/api/profile/email")
                        .header(HttpHeaders.AUTHORIZATION, bearer(studentToken))
                        .contentType(APPLICATION_JSON)
                        .content("{\"email\":\"changed-student@smartfix.test\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("changed-student@smartfix.test"));

        assertEquals(student.getId(),
                userRepository.findByEmailIgnoreCase("changed-student@smartfix.test").orElseThrow().getId());
        assertTrue(userRepository.findByEmailIgnoreCase(originalEmail).isEmpty());

        mockMvc.perform(patch("/api/profile/password")
                        .header(HttpHeaders.AUTHORIZATION, bearer(studentToken))
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"currentPassword":"Secret1","newPassword":"NewStrong1",
                                 "confirmPassword":"NewStrong1"}
                                """))
                .andExpect(status().isOk());

        User changed = userRepository.findById(student.getId()).orElseThrow();
        assertTrue(passwordEncoder.matches("NewStrong1", changed.getPassword()));
        assertNotNull(changed.getPasswordChangedAt());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"email":"changed-student@smartfix.test","password":"NewStrong1"}
                                """))
                .andExpect(status().isOk());
    }

    @Test
    void deactivatesAndReactivatesStaff() throws Exception {
        mockMvc.perform(patch("/api/admin/staff/{id}/deactivate", staff.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        assertFalse(userRepository.findById(staff.getId()).orElseThrow().getActive());

        mockMvc.perform(patch("/api/admin/staff/{id}/activate", staff.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void deactivatedAccountCannotLoginOrReuseJwtAndReactivationPreservesData() throws Exception {
        String loginBody = """
                {"email":"%s","password":"Secret1"}
                """.formatted(student.getEmail());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"WrongSecret1"}
                                """.formatted(student.getEmail())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid email or password"));

        Complaint complaint = new Complaint();
        complaint.setTitle("Account status test");
        complaint.setDescription("Preserve related records");
        complaint.setLocation("Room 204");
        complaint.setPriority("MEDIUM");
        complaint.setStatus("RESOLVED");
        complaint.setCreatedBy(student);
        complaint.setDepartment(department);
        complaint.setCreatedAt(LocalDateTime.now());
        complaint.setResolvedAt(LocalDateTime.now());
        complaint = saveComplaint(complaint);

        Assignment assignment = new Assignment();
        assignment.setComplaint(complaint);
        assignment.setStaff(staff);
        assignment.setAssignedBy(admin);
        assignment.setAssignedAt(LocalDateTime.now());
        assignmentRepository.saveAndFlush(assignment);

        ComplaintHistory history = new ComplaintHistory();
        history.setComplaint(complaint);
        history.setOldStatus("IN_PROGRESS");
        history.setNewStatus("RESOLVED");
        history.setChangedBy(staff);
        history.setRemarks("Repair completed");
        history.setChangedAt(LocalDateTime.now());
        complaintHistoryRepository.saveAndFlush(history);

        Feedback feedback = new Feedback();
        feedback.setComplaint(complaint);
        feedback.setUser(student);
        feedback.setRating(4);
        feedback.setComment("Resolved");
        feedback.setSatisfied(true);
        feedback.setCreatedAt(LocalDateTime.now());
        feedbackRepository.saveAndFlush(feedback);

        String passwordHash = student.getPassword();
        mockMvc.perform(patch("/api/admin/dashboard/users/{id}/status", student.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(APPLICATION_JSON)
                        .content("{\"active\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"WrongSecret1"}
                                """.formatted(student.getEmail())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid email or password"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(
                        "Your account has been deactivated by the administrator. Please contact your college administrator for assistance."))
                .andExpect(jsonPath("$.token").doesNotExist());

        mockMvc.perform(get("/api/profile")
                        .header(HttpHeaders.AUTHORIZATION, bearer(studentToken)))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(patch("/api/admin/dashboard/users/{id}/status", student.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(APPLICATION_JSON)
                        .content("{\"active\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(true));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());

        mockMvc.perform(get("/api/profile")
                        .header(HttpHeaders.AUTHORIZATION, bearer(studentToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(student.getEmail()));

        User reactivated = userRepository.findById(student.getId()).orElseThrow();
        assertTrue(reactivated.getActive());
        assertEquals(passwordHash, reactivated.getPassword());
        assertEquals("STUDENT User", reactivated.getName());
        assertEquals(complaint.getId(),
                complaintRepository.findById(complaint.getId()).orElseThrow().getId());
        assertEquals(1, assignmentRepository.findByComplaint_Id(complaint.getId()).size());
        assertEquals("Repair completed", complaintHistoryRepository
                .findByComplaint_IdOrderByChangedAtAsc(complaint.getId()).get(0).getRemarks());
        assertEquals("Resolved", feedbackRepository
                .findByComplaint_Id(complaint.getId()).orElseThrow().getComment());
    }

    @Test
    void onlyAdminCanManageStaffAndAdminCannotDeactivateSelf() throws Exception {
        mockMvc.perform(get("/api/admin/staff"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/admin/staff").header(HttpHeaders.AUTHORIZATION, bearer(staffToken)))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/admin/staff/{id}/deactivate", admin.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("User is not a staff member"));
        assertTrue(userRepository.findById(admin.getId()).orElseThrow().getActive());
    }

    @Test
    void inactiveStaffCannotReceiveNewAssignments() throws Exception {
        staff.setActive(false);
        userRepository.saveAndFlush(staff);
        Complaint complaint = new Complaint();
        complaint.setTitle("Broken light");
        complaint.setDescription("Light is broken");
        complaint.setLocation("Block A");
        complaint.setPriority("MEDIUM");
        complaint.setStatus("SUBMITTED");
        complaint.setDepartment(department);
        complaint.setCreatedAt(LocalDateTime.now());
        complaint = saveComplaint(complaint);

        mockMvc.perform(post("/api/assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"complaintId":%d,"staffId":%d}
                                """.formatted(complaint.getId(), staff.getId())))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Staff member is inactive"));
    }

    @Test
    void studentCanViewPublicComplaintWithoutPersonalInformation() throws Exception {
        User otherStudent = saveUser("other@student.test", "STUDENT", true);
        Complaint publicComplaint = new Complaint();
        publicComplaint.setTitle("Wi-Fi is down");
        publicComplaint.setDescription("Wireless access is unavailable in Room 204");
        publicComplaint.setLocation("Room 204");
        publicComplaint.setPriority("MEDIUM");
        publicComplaint.setStatus("IN_PROGRESS");
        publicComplaint.setCreatedBy(otherStudent);
        publicComplaint.setDepartment(department);
        publicComplaint.setCreatedAt(LocalDateTime.now());
        publicComplaint = saveComplaint(publicComplaint);

        mockMvc.perform(get("/api/complaints/public")
                        .header(HttpHeaders.AUTHORIZATION, bearer(studentToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(publicComplaint.getId()))
                .andExpect(jsonPath("$[0].title").value("Wi-Fi is down"))
                .andExpect(jsonPath("$[0].departmentName").value("Electrical"))
                .andExpect(jsonPath("$[0].createdBy").doesNotExist())
                .andExpect(jsonPath("$[0].email").doesNotExist())
                .andExpect(jsonPath("$[0].userId").doesNotExist());
    }

    @Test
    void detectsSimilarSameDepartmentComplaintsAndIgnoresDifferentDepartment() throws Exception {
        User otherStudent = saveUser("other@student.test", "STUDENT", true);
        Complaint matching = new Complaint();
        matching.setTitle("WiFi not working");
        matching.setDescription("Internet is unavailable in the computer lab");
        matching.setLocation("Computer Lab 204");
        matching.setPriority("MEDIUM");
        matching.setStatus("IN_PROGRESS");
        matching.setCreatedBy(otherStudent);
        matching.setDepartment(department);
        matching.setCreatedAt(LocalDateTime.now());
        saveComplaint(matching);

        Department plumbing = new Department();
        plumbing.setName("Plumbing");
        plumbing.setDescription("Plumbing maintenance");
        plumbing.setActive(true);
        plumbing = departmentRepository.saveAndFlush(plumbing);

        Complaint otherDepartment = new Complaint();
        otherDepartment.setTitle("WiFi not working");
        otherDepartment.setDescription("Internet is unavailable in the computer lab");
        otherDepartment.setLocation("Computer Lab 204");
        otherDepartment.setPriority("MEDIUM");
        otherDepartment.setStatus("SUBMITTED");
        otherDepartment.setCreatedBy(otherStudent);
        otherDepartment.setDepartment(plumbing);
        otherDepartment.setCreatedAt(LocalDateTime.now());
        saveComplaint(otherDepartment);

        mockMvc.perform(post("/api/complaints/similar")
                        .header(HttpHeaders.AUTHORIZATION, bearer(studentToken))
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"departmentId":%d,"location":"Computer Lab 204",
                                 "title":"Wifi connection issue","description":"Internet unavailable in computer lab"}
                                """.formatted(department.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("WiFi not working"))
                .andExpect(jsonPath("$[0].status").value("IN_PROGRESS"));

        mockMvc.perform(post("/api/complaints/similar")
                        .header(HttpHeaders.AUTHORIZATION, bearer(studentToken))
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"departmentId":%d,"location":"Server Room",
                                 "title":"Printer jam","description":"Paper jam in the first floor printer"}
                                """.formatted(plumbing.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void resolvedComplaintIsDetectedAndUnrelatedComplaintIsNotMatched() throws Exception {
        User otherStudent = saveUser("other@student.test", "STUDENT", true);
        Complaint resolved = new Complaint();
        resolved.setTitle("Projector not displaying");
        resolved.setDescription("Projector is blank in Room 204");
        resolved.setLocation("Room 204");
        resolved.setPriority("MEDIUM");
        resolved.setStatus("RESOLVED");
        resolved.setCreatedBy(otherStudent);
        resolved.setDepartment(department);
        resolved.setResolvedAt(LocalDateTime.now().minusDays(1));
        resolved.setCreatedAt(LocalDateTime.now().minusDays(2));
        saveComplaint(resolved);

        mockMvc.perform(post("/api/complaints/similar")
                        .header(HttpHeaders.AUTHORIZATION, bearer(studentToken))
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"departmentId":%d,"location":"Room 204",
                                 "title":"Projector blank","description":"Projector display is not working"}
                                """.formatted(department.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].status").value("RESOLVED"));

        mockMvc.perform(post("/api/complaints/similar")
                        .header(HttpHeaders.AUTHORIZATION, bearer(studentToken))
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"departmentId":%d,"location":"Room 204",
                                 "title":"Replace chair","description":"Chair leg is broken"}
                                """.formatted(department.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void feedbackCanBeSubmittedAgainAfterReopeningAndSatisfiedFeedbackClosesComplaint() throws Exception {
        Complaint complaint = createAssignedComplaint();

        mockMvc.perform(patch("/api/complaints/{id}/status", complaint.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(staffToken))
                        .contentType(APPLICATION_JSON)
                        .content("{\"status\":\"IN_PROGRESS\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        mockMvc.perform(patch("/api/complaints/{id}/status", complaint.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(staffToken))
                        .contentType(APPLICATION_JSON)
                        .content("{\"status\":\"RESOLVED\",\"remarks\":\"Initial repair complete\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));

        mockMvc.perform(post("/api/complaints/{id}/feedback", complaint.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(studentToken))
                        .contentType(APPLICATION_JSON)
                        .content("{\"rating\":2,\"comment\":\"Still needs work\",\"satisfied\":false}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.satisfied").value(false));

        mockMvc.perform(patch("/api/complaints/{id}/reopen", complaint.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REOPENED"));

        mockMvc.perform(post("/api/complaints/{id}/feedback", complaint.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(studentToken))
                        .contentType(APPLICATION_JSON)
                        .content("{\"rating\":3,\"comment\":\"Too early\",\"satisfied\":true}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/complaints/{id}/status", complaint.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(staffToken))
                        .contentType(APPLICATION_JSON)
                        .content("{\"status\":\"IN_PROGRESS\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        mockMvc.perform(patch("/api/complaints/{id}/status", complaint.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(staffToken))
                        .contentType(APPLICATION_JSON)
                        .content("{\"status\":\"RESOLVED\",\"remarks\":\"Reopened work complete\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));

        mockMvc.perform(post("/api/complaints/{id}/feedback", complaint.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(studentToken))
                        .contentType(APPLICATION_JSON)
                        .content("{\"rating\":5,\"comment\":\"Fixed satisfactorily\",\"satisfied\":true}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rating").value(5))
                .andExpect(jsonPath("$.satisfied").value(true));

        mockMvc.perform(patch("/api/complaints/{id}/close", complaint.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));

        assertEquals(1, feedbackRepository.count());
        assertTrue(feedbackRepository.findByComplaint_Id(complaint.getId()).orElseThrow().getSatisfied());
        assertEquals(6, complaintHistoryRepository.findByComplaint_IdOrderByChangedAtAsc(complaint.getId()).size());
    }

    @Test
    void dashboardStatusCountsMoveWithCurrentComplaintStatusAndRemainScoped() throws Exception {
        Complaint complaint = createAssignedComplaint();

        mockMvc.perform(get("/api/assignments/status-counts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(staffToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ASSIGNED").value(1))
                .andExpect(jsonPath("$.IN_PROGRESS").value(0))
                .andExpect(jsonPath("$.RESOLVED").value(0));

        mockMvc.perform(patch("/api/complaints/{id}/status", complaint.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(staffToken))
                        .contentType(APPLICATION_JSON)
                        .content("{\"status\":\"IN_PROGRESS\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/assignments/status-counts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(staffToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ASSIGNED").value(0))
                .andExpect(jsonPath("$.IN_PROGRESS").value(1));

        mockMvc.perform(patch("/api/complaints/{id}/status", complaint.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(staffToken))
                        .contentType(APPLICATION_JSON)
                        .content("{\"status\":\"RESOLVED\",\"remarks\":\"Resolved\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/assignments/status-counts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(staffToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.IN_PROGRESS").value(0))
                .andExpect(jsonPath("$.RESOLVED").value(1));

        mockMvc.perform(get("/api/admin/dashboard/summary")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCounts.RESOLVED").value(1))
                .andExpect(jsonPath("$.statusCounts.REOPENED").value(0))
                .andExpect(jsonPath("$.statusCounts.CLOSED").value(0));
    }

    @Test
    void reassignmentKeepsOneAssignmentAndDoesNotDuplicateStaffCounts() throws Exception {
        Complaint complaint = createAssignedComplaint();

        User secondStaff = saveUser("second-staff@smartfix.test", "STAFF", true);
        secondStaff.setDepartment(department);
        secondStaff = userRepository.saveAndFlush(secondStaff);
        String secondStaffToken = jwtService.generateToken(secondStaff);

        mockMvc.perform(post("/api/assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"complaintId":%d,"staffId":%d}
                                """.formatted(complaint.getId(), secondStaff.getId())))
                .andExpect(status().isCreated());

        assertEquals(1, assignmentRepository.findByComplaint_Id(complaint.getId()).size());

        mockMvc.perform(get("/api/assignments/status-counts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(staffToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ASSIGNED").value(0));

        mockMvc.perform(get("/api/assignments/status-counts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(secondStaffToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ASSIGNED").value(1));
    }

    @Test
    void rejectsFeedbackFromUnrelatedStudentAndRejectsDuplicateAndInvalidClose() throws Exception {
        Complaint complaint = createAssignedComplaint();
        User unrelated = saveUser("other-student@smartfix.test", "STUDENT", true);
        String unrelatedToken = jwtService.generateToken(unrelated);

        complaint.setStatus("RESOLVED");
        complaint.setResolvedAt(LocalDateTime.now().minusMinutes(1));
        complaintRepository.saveAndFlush(complaint);

        mockMvc.perform(post("/api/complaints/{id}/feedback", complaint.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(unrelatedToken))
                        .contentType(APPLICATION_JSON)
                        .content("{\"rating\":5,\"satisfied\":true}"))
                .andExpect(status().isForbidden());

        complaint.setStatus("IN_PROGRESS");
        complaintRepository.saveAndFlush(complaint);

        mockMvc.perform(post("/api/complaints/{id}/feedback", complaint.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(studentToken))
                        .contentType(APPLICATION_JSON)
                        .content("{\"rating\":5,\"satisfied\":true}"))
                .andExpect(status().isBadRequest());

        complaint.setStatus("RESOLVED");
        complaint.setResolvedAt(LocalDateTime.now().minusMinutes(1));
        complaintRepository.saveAndFlush(complaint);

        mockMvc.perform(patch("/api/complaints/{id}/close", complaint.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/complaints/{id}/feedback", complaint.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(studentToken))
                        .contentType(APPLICATION_JSON)
                        .content("{\"rating\":2,\"comment\":\"Not fixed\",\"satisfied\":false}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/complaints/{id}/feedback", complaint.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(studentToken))
                        .contentType(APPLICATION_JSON)
                        .content("{\"rating\":3,\"comment\":\"Duplicate\",\"satisfied\":true}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/complaints/{id}/close", complaint.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void forgotPasswordReturnsGenericResponseForKnownAndUnknownEmail() throws Exception {
        mockMvc.perform(post("/api/auth/forgot-password").with(request -> {
                    request.setRemoteAddr("10.0.0.1"); return request;
                }).contentType(APPLICATION_JSON)
                        .content("""
                                {"email":"staff@smartfix.test"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value(containsString("If an account exists")));

        verify(mailSender).send(any(SimpleMailMessage.class));

        mockMvc.perform(post("/api/auth/forgot-password").with(request -> {
                    request.setRemoteAddr("10.0.0.2"); return request;
                }).contentType(APPLICATION_JSON)
                        .content("""
                                {"email":"unknown@smartfix.test"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value(containsString("If an account exists")));
    }

    @Test
    void resetPasswordStoresBcryptPasswordAndRejectsReuse() throws Exception {
        String rawToken = requestResetAndExtractToken("10.0.0.3");
        mockMvc.perform(post("/api/auth/reset-password").contentType(APPLICATION_JSON)
                        .content("""
                                {"token":"%s","newPassword":"NewSecret1","confirmPassword":"NewSecret1"}
                                """.formatted(rawToken)))
                .andExpect(status().isOk());

        User updated = userRepository.findById(staff.getId()).orElseThrow();
        assertTrue(updated.getPassword().startsWith("$2"));
        assertTrue(passwordEncoder.matches("NewSecret1", updated.getPassword()));
        assertFalse(passwordEncoder.matches("Secret1", updated.getPassword()));
        assertNotNull(tokenRepository.findByTokenHash(sha256(rawToken)).orElseThrow().getUsedAt());

        mockMvc.perform(post("/api/auth/reset-password").contentType(APPLICATION_JSON)
                        .content("""
                                {"token":"%s","newPassword":"Another1","confirmPassword":"Another1"}
                                """.formatted(rawToken)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsInvalidExpiredMismatchAndInactiveResetTokens() throws Exception {
        mockMvc.perform(post("/api/auth/reset-password").contentType(APPLICATION_JSON)
                        .content("""
                                {"token":"not-valid","newPassword":"NewSecret1","confirmPassword":"NewSecret1"}
                                """))
                .andExpect(status().isBadRequest());

        String expired = saveToken(staff, "expired-token", LocalDateTime.now().minusMinutes(1), null);
        mockMvc.perform(post("/api/auth/reset-password").contentType(APPLICATION_JSON)
                        .content("""
                                {"token":"%s","newPassword":"NewSecret1","confirmPassword":"NewSecret1"}
                                """.formatted(expired)))
                .andExpect(status().isBadRequest());

        String mismatch = saveToken(staff, "mismatch-token", LocalDateTime.now().plusMinutes(15), null);
        mockMvc.perform(post("/api/auth/reset-password").contentType(APPLICATION_JSON)
                        .content("""
                                {"token":"%s","newPassword":"NewSecret1","confirmPassword":"Different1"}
                                """.formatted(mismatch)))
                .andExpect(status().isBadRequest());

        User inactive = saveUser("inactive@smartfix.test", "STAFF", false);
        String inactiveToken = saveToken(inactive, "inactive-token", LocalDateTime.now().plusMinutes(15), null);
        mockMvc.perform(post("/api/auth/reset-password").contentType(APPLICATION_JSON)
                        .content("""
                                {"token":"%s","newPassword":"NewSecret1","confirmPassword":"NewSecret1"}
                                """.formatted(inactiveToken)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void resetTokensAreStoredOnlyAsHashes() {
        String rawToken = "known-raw-token";
        saveToken(staff, rawToken, LocalDateTime.now().plusMinutes(15), null);
        String stored = tokenRepository.findByTokenHash(sha256(rawToken)).orElseThrow().getTokenHash();
        assertNotEquals(rawToken, stored);
        assertEquals(64, stored.length());
        assertEquals(stored, sha256(rawToken));
    }

    private String requestResetAndExtractToken(String remoteAddress) throws Exception {
        mockMvc.perform(post("/api/auth/forgot-password").with(request -> {
                    request.setRemoteAddr(remoteAddress); return request;
                }).contentType(APPLICATION_JSON)
                        .content("""
                            {"email":"STAFF@SMARTFIX.TEST"}
                                """))
                .andExpect(status().isOk());

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());
        String text = captor.getValue().getText();
        String encodedToken = text.substring(text.indexOf("token=") + 6).split("\\s")[0];
        return URLDecoder.decode(encodedToken, StandardCharsets.UTF_8);
    }

    private User saveUser(String email, String role, boolean active) {
        User user = new User();
        user.setName(role + " User");
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode("Secret1"));
        user.setRole(role);
        user.setActive(active);
        user.setCreatedAt(LocalDateTime.now());
        return userRepository.saveAndFlush(user);
    }

    private Complaint saveComplaint(Complaint complaint) {
        return complaintRepository.saveAndFlush(complaint);
    }

    private Complaint createAssignedComplaint() {
        Complaint complaint = new Complaint();
        complaint.setTitle("Recurring repair");
        complaint.setDescription("The repair needs a follow-up");
        complaint.setLocation("Block A");
        complaint.setPriority("MEDIUM");
        complaint.setStatus("ASSIGNED");
        complaint.setCreatedBy(student);
        complaint.setDepartment(department);
        complaint.setCreatedAt(LocalDateTime.now());
        complaint = saveComplaint(complaint);

        Assignment assignment = new Assignment();
        assignment.setComplaint(complaint);
        assignment.setStaff(staff);
        assignment.setAssignedBy(admin);
        assignment.setAssignedAt(LocalDateTime.now());
        assignmentRepository.saveAndFlush(assignment);
        return complaint;
    }

    private String saveToken(User user, String rawToken, LocalDateTime expiresAt, LocalDateTime usedAt) {
        PasswordResetToken token = new PasswordResetToken();
        token.setUser(user);
        token.setTokenHash(sha256(rawToken));
        token.setExpiresAt(expiresAt);
        token.setUsedAt(usedAt);
        tokenRepository.saveAndFlush(token);
        return rawToken;
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }

    private String sha256(String value) {
        try {
            return java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    @TestConfiguration
    static class MailTestConfiguration {
        @Bean
        @Primary
        JavaMailSender javaMailSender() {
            return mock(JavaMailSender.class);
        }
    }
}
