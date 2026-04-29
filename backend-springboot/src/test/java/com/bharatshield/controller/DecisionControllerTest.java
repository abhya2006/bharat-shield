package com.bharatshield.controller;

import com.bharatshield.dto.DecisionApplyRequest;
import com.bharatshield.dto.DecisionApplyResponse;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DecisionControllerTest {
    private final DecisionController controller = new DecisionController();

    @Test
    void challengesMediumRiskPaymentsInsteadOfBlindlyBlocking() {
        DecisionApplyResponse response = controller.apply(new DecisionApplyRequest(
                0.40,
                0.40,
                List.of("high_value", "step_up_required")
        ));

        assertThat(response.decision()).isEqualTo("CHALLENGE");
        assertThat(response.controls()).contains("step_up_otp");
    }

    @Test
    void blocksWhenLocalGlobalAndSignalRiskCombine() {
        DecisionApplyResponse response = controller.apply(new DecisionApplyRequest(
                0.75,
                0.84,
                List.of("mule_beneficiary", "geo_mismatch", "device_change")
        ));

        assertThat(response.decision()).isEqualTo("BLOCK");
        assertThat(response.controls()).contains("freeze_transaction_before_execution");
    }
}
