package dev.kholid.deviceinfo.ui.dashboard

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.kholid.deviceinfo.data.fake.FakeDeviceRepository
import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.HealthSummary
import dev.kholid.deviceinfo.ui.theme.DeviceInfoTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DashboardScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsGaugesAndHealthFromFakeState() {
        val live = FakeDeviceRepository.sampleLiveMetrics()
        composeRule.setContent {
            DeviceInfoTheme(dynamicColor = false) {
                DashboardScreen(
                    state = DashboardUiState.Content(
                        identity = FakeDeviceRepository.sampleIdentity(),
                        live = live,
                        health = HealthSummary.from(live),
                    ),
                    onRetry = {},
                )
            }
        }

        composeRule.onNodeWithText("CPU").assertExists()
        composeRule.onNodeWithText("37%").assertExists()
        composeRule.onNodeWithText("Kesehatan Perangkat").assertExists()
    }

    @Test
    fun showsErrorReasonWhenDeviceDataFails() {
        composeRule.setContent {
            DeviceInfoTheme(dynamicColor = false) {
                DashboardScreen(
                    state = DashboardUiState.Unavailable(DataStatus.Error("Gagal membaca data")),
                    onRetry = {},
                )
            }
        }

        composeRule.onNodeWithText("Gagal membaca data").assertExists()
    }
}
