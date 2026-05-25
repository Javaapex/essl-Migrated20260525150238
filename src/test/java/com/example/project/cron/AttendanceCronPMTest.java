package com.example.project.cron;

import com.example.project.controller.AttendanceController;
import com.example.project.service.WeeklyAttendanceReportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AttendanceCronPMTest {

    @Mock
    private WeeklyAttendanceReportService weeklyReportService;

    @Mock
    private AttendanceController attendanceController;

    @InjectMocks
    private AttendanceCronPM attendanceCronPM;

    @BeforeEach
    void setUp() {
        // InjectMocks handles initialization
    }

    // ===================== sendDailyEmail tests =====================

    @Test
    void sendDailyEmail_shouldCallAttendanceControllerWithCronSource() throws Exception {
        attendanceCronPM.sendDailyEmail();

        verify(attendanceController, times(1))
                .sendAttendanceEmailHtml(null, null, null, "Cron");
    }

    @Test
    void sendDailyEmail_shouldNotPropagateExceptionWhenControllerThrows() throws Exception {
        doThrow(new RuntimeException("Controller failure"))
                .when(attendanceController)
                .sendAttendanceEmailHtml(null, null, null, "Cron");

        // Should not throw - exception is caught internally
        attendanceCronPM.sendDailyEmail();

        verify(attendanceController, times(1))
                .sendAttendanceEmailHtml(null, null, null, "Cron");
    }

    @Test
    void sendDailyEmail_shouldCallControllerExactlyOnce() throws Exception {
        attendanceCronPM.sendDailyEmail();

        verify(attendanceController, times(1))
                .sendAttendanceEmailHtml(any(), any(), any(), eq("Cron"));
        verifyNoMoreInteractions(attendanceController);
    }

    @Test
    void sendDailyEmail_shouldPassNullParametersForFirstThreeArgs() throws Exception {
        attendanceCronPM.sendDailyEmail();

        verify(attendanceController).sendAttendanceEmailHtml(
                isNull(), isNull(), isNull(), eq("Cron")
        );
    }

    @Test
    void sendDailyEmail_shouldHandleCheckedExceptionFromController() throws Exception {
        doThrow(new Exception("Checked exception"))
                .when(attendanceController)
                .sendAttendanceEmailHtml(null, null, null, "Cron");

        // Should not throw
        attendanceCronPM.sendDailyEmail();

        verify(attendanceController, times(1))
                .sendAttendanceEmailHtml(null, null, null, "Cron");
    }

    // ===================== sendWeeklyEmail tests =====================

    @Test
    void sendWeeklyEmail_shouldCallWeeklyReportServiceToGetWeekStart() throws Exception {
        LocalDate today = LocalDate.now();
        LocalDate monday = today.with(java.time.DayOfWeek.MONDAY);
        when(weeklyReportService.getWeekStartMonday(any(LocalDate.class))).thenReturn(monday);

        attendanceCronPM.sendWeeklyEmail();

        verify(weeklyReportService, times(1)).getWeekStartMonday(any(LocalDate.class));
    }

    @Test
    void sendWeeklyEmail_shouldCallControllerWithPreviousMondayAndCronSource() throws Exception {
        LocalDate today = LocalDate.now();
        LocalDate currentMonday = LocalDate.of(2024, 1, 15); // a Monday
        LocalDate previousMonday = currentMonday.minusWeeks(1); // 2024-01-08

        when(weeklyReportService.getWeekStartMonday(any(LocalDate.class))).thenReturn(currentMonday);

        attendanceCronPM.sendWeeklyEmail();

        verify(attendanceController, times(1))
                .sendWeeklyAttendanceEmailHtml(previousMonday.toString(), "Cron");
    }

    @Test
    void sendWeeklyEmail_shouldPassCorrectPreviousMondayDate() throws Exception {
        LocalDate currentMonday = LocalDate.of(2024, 3, 11); // Monday March 11
        LocalDate expectedPreviousMonday = LocalDate.of(2024, 3, 4); // Monday March 4

        when(weeklyReportService.getWeekStartMonday(any(LocalDate.class))).thenReturn(currentMonday);

        attendanceCronPM.sendWeeklyEmail();

        verify(attendanceController).sendWeeklyAttendanceEmailHtml(
                eq(expectedPreviousMonday.toString()), eq("Cron")
        );
    }

    @Test
    void sendWeeklyEmail_shouldNotPropagateExceptionWhenWeeklyServiceThrows() throws Exception {
        when(weeklyReportService.getWeekStartMonday(any(LocalDate.class)))
                .thenThrow(new RuntimeException("Service failure"));

        // Should not throw - exception is caught internally
        attendanceCronPM.sendWeeklyEmail();

        verify(weeklyReportService, times(1)).getWeekStartMonday(any(LocalDate.class));
        verify(attendanceController, never()).sendWeeklyAttendanceEmailHtml(any(), any());
    }

    @Test
    void sendWeeklyEmail_shouldNotPropagateExceptionWhenController