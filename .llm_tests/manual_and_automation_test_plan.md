# Test Plan: Migrated Java Spring Boot Attendance Project

---

## 1. Unit Test Inventory

### 1.1 `ProjectApplication`

| Class/Method | What to Assert |
|---|---|
| `main()` | Application context loads without errors; `@EnableScheduling` bean is registered; `@SpringBootApplication` triggers component scan |
| Context Load | All beans (`AttendanceController`, `AttendanceCronPM`, services, `SoapClient`) are present in context |

```java
@SpringBootTest
class ProjectApplicationTest {
    @Autowired ApplicationContext ctx;

    @Test void contextLoads() { assertNotNull(ctx); }

    @Test void schedulingEnabled() {
        assertNotNull(ctx.getBean(AttendanceCronPM.class));
    }
}
```

---

### 1.2 `AttendanceController`

| Method | Inputs | Assert |
|---|---|---|
| `buildSummary(int, String)` | `(1, "Manual")` | Returns `"1 Employee (Manual)"` |
| `buildSummary(int, String)` | `(5, "Manual")` | Returns `"5 Employees (Manual)"` |
| `buildSummary(int, String)` | `(1, "SOAP")` | Returns `"1 Employee"` (no Manual label) |
| `buildSummary(int, String)` | `(0, "Manual")` | Returns `"0 Employees (Manual)"` |
| `sendAttendanceEmailHtml()` | Valid date range | Returns `200 OK` with summary body |
| `sendAttendanceEmailHtml()` | Null params (Cron call) | Defaults to today's date; no NPE thrown |
| `sendAttendanceEmailHtml()` | SOAP failure | Returns `500` or graceful error response |

```java
@ExtendWith(MockitoExtension.class)
class AttendanceControllerTest {

    @InjectMocks AttendanceController controller;
    @Mock AttendanceService attendanceService;
    @Mock SoapClient soapClient;
    @Mock EmailService emailService;
    @Mock WeeklyAttendanceReportService weeklyReportService;
    @Mock AttendanceReportLogService reportLogService;

    @Test void buildSummary_singular_manual() {
        String result = invokePrivate("buildSummary", 1, "Manual");
        assertEquals("1 Employee (Manual)", result);
    }

    @Test void buildSummary_plural_manual() {
        String result = invokePrivate("buildSummary", 5, "Manual");
        assertEquals("5 Employees (Manual)", result);
    }

    @Test void buildSummary_nonManual_source() {
        String result = invokePrivate("buildSummary", 3, "SOAP");
        assertFalse(result.contains("Manual"));
    }
}
```

---

### 1.3 `AttendanceCronPM`

| Method | Inputs | Assert |
|---|---|---|
| `sendDailyEmail()` | Normal execution | `attendanceController.sendAttendanceEmailHtml()` called once with `(null, null, null, "Cron")` |
| `sendDailyEmail()` | Controller throws `RuntimeException` | Exception is caught; no re-throw; error is logged |
| Cron expression | `"0 0 21 * * *"` | Parses as valid cron; fires at 21:00 daily |

```java
@ExtendWith(MockitoExtension.class)
class AttendanceCronPMTest {

    @Mock WeeklyAttendanceReportService weeklyReportService;
    @Mock AttendanceController attendanceController;
    @InjectMocks AttendanceCronPM cron;

    @Test void sendDailyEmail_callsController() {
        cron.sendDailyEmail();
        verify(attendanceController, times(1))
            .sendAttendanceEmailHtml(null, null, null, "Cron");
    }

    @Test void sendDailyEmail_exceptionIsSuppressed() {
        doThrow(new RuntimeException("SOAP down"))
            .when(attendanceController)
            .sendAttendanceEmailHtml(any(), any(), any(), eq("Cron"));
        assertDoesNotThrow(() -> cron.sendDailyEmail());
    }

    @Test void cronExpression_isValid() {
        CronExpression expr = CronExpression.parse("0 0 21 * * *");
        assertNotNull(expr);
    }
}
```

---

### 1.4 Supporting Services (Stub Assertions)

| Class | Key Assertions |
|---|---|
| `AttendanceService` | Returns `List<AttendanceRecord>` for valid date; returns empty list for no-data date |
| `EmailService` | `sendHtmlEmail()` invoked with non-null recipient, subject, body |
| `SoapClient` | Returns valid `SOAPMessage` for correct endpoint; throws on timeout |
| `SoapParser` | Parses `SOAPMessage` into `AttendanceSoapData`; handles malformed XML gracefully |
| `WeeklyAttendanceReportService` | Generates report for correct week range; handles empty attendance list |
| `AttendanceReportLogService` | Persists `AttendanceReportLog`; retrieves log by date |

---

## 2. Automated Test Plan

### 2.1 Integration Tests

```
@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureMockMvc
```

| Test ID | Endpoint | Method | Scenario | Expected |
|---|---|---|---|---|
| IT-01 | `/api/attendance` | `POST` | Valid date range, SOAP returns data | `200 OK`, JSON body with record count |
| IT-02 | `/api/attendance` | `POST` | Empty date range | `200 OK`, summary shows `0 Employees` |
| IT-03 | `/api