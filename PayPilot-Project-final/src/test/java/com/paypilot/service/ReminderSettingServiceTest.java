package com.paypilot.service;

import com.paypilot.entity.ReminderSetting;
import com.paypilot.repository.ReminderSettingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ReminderSettingServiceTest {

    @Mock
    private ReminderSettingRepository repo;

    @InjectMocks
    private ReminderSettingService reminderSettingService;

    private ReminderSetting reminderSetting;

    @BeforeEach
    void setUp() {
        reminderSetting = new ReminderSetting();
        reminderSetting.setId(1L);
        reminderSetting.setUserId(1L);
        reminderSetting.setBillId(1L);
        reminderSetting.setReminderDaysBefore(2);
        reminderSetting.setEnabled(true);
    }

    @Test
    void add_shouldReturnSavedReminderSetting() {
        when(repo.save(any(ReminderSetting.class))).thenReturn(reminderSetting);

        ReminderSetting result = reminderSettingService.add(reminderSetting);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(repo).save(reminderSetting);
    }

    @Test
    void getAll_shouldReturnAllReminderSettings() {
        when(repo.findAll()).thenReturn(Arrays.asList(reminderSetting));

        List<ReminderSetting> result = reminderSettingService.getAll();

        assertThat(result).hasSize(1);
        verify(repo).findAll();
    }

    @Test
    void getByUserId_shouldReturnUserReminderSettings() {
        when(repo.findByUserIdOrderByIdDesc(1L)).thenReturn(Arrays.asList(reminderSetting));

        List<ReminderSetting> result = reminderSettingService.getByUserId(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getUserId()).isEqualTo(1L);
        verify(repo).findByUserIdOrderByIdDesc(1L);
    }

    @Test
    void delete_shouldDeleteReminderSetting() {
        reminderSettingService.delete(1L);

        verify(repo).deleteById(1L);
    }
}
