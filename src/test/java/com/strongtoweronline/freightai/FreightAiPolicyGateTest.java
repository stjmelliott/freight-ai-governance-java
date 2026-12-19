package com.strongtoweronline.freightai;

import com.strongtoweronline.freightai.FreightWorkflowGuardrail.ActorRole;
import com.strongtoweronline.freightai.RiskTierAssessment.GateDecision;
import com.strongtoweronline.freightai.RiskTierAssessment.RiskTier;
import com.strongtoweronline.freightai.RiskTierAssessment.WorkflowDomain;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FreightAiPolicyGateTest {

    private final FreightAiPolicyGate gate = new FreightAiPolicyGate();

    @Test
    void readOnlyTrackingQueryAllowsAutonomous() {
        FreightWorkflowGuardrail req = FreightWorkflowGuardrail
                .builder(WorkflowDomain.SHIPPER_TRACKING_QUERY, ActorRole.DISPATCHER)
                .build();

        RiskTierAssessment res = gate.evaluate(req);
        assertEquals(RiskTier.TIER_0_READ_ONLY, res.getRiskTier());
        assertEquals(GateDecision.ALLOW_AUTONOMOUS, res.getDecision());
        assertFalse(res.isBlocked());
    }

    @Test
    void edi210BillingRequiresHardHumanClickGate() {
        FreightWorkflowGuardrail req = FreightWorkflowGuardrail
                .builder(WorkflowDomain.EDI_210_BILLING, ActorRole.BILLING_CLERK)
                .dollarExposureUsd(new BigDecimal("1850.00"))
                .affectsExternalParty(true)
                .postsToAccounting(true)
                .reversibleWithinWindow(false)
                .build();

        RiskTierAssessment res = gate.evaluate(req);
        assertEquals(RiskTier.TIER_3_HARD_HUMAN_GATE, res.getRiskTier());
        assertEquals(GateDecision.REQUIRE_HARD_HUMAN_CLICK_GATE, res.getDecision());
        assertTrue(res.getRiskTier().requiresExplicitHumanClick());
        assertEquals("POLICY-TIER3-005", res.getPolicyRuleId());
    }

    @Test
    void unverifiedFmcsaCarrierVettingBlocksFailClosed() {
        FreightWorkflowGuardrail req = FreightWorkflowGuardrail
                .builder(WorkflowDomain.CARRIER_VETTING, ActorRole.BROKER_REP)
                .fmcsaAuthorityVerified(false)
                .build();

        RiskTierAssessment res = gate.evaluate(req);
        assertEquals(GateDecision.DENY_POLICY_VIOLATION, res.getDecision());
        assertTrue(res.isBlocked());
        assertEquals("POLICY-FMCSA-003", res.getPolicyRuleId());
    }

    @Test
    void marginFloorBreachEscalatesToTier3() {
        FreightWorkflowGuardrail req = FreightWorkflowGuardrail
                .builder(WorkflowDomain.DISPATCH_ASSIGNMENT, ActorRole.BROKER_REP)
                .dollarExposureUsd(new BigDecimal("1400.00"))
                .marginPercent(new BigDecimal("2.40"))
                .minimumMarginPercent(new BigDecimal("6.00"))
                .build();

        RiskTierAssessment res = gate.evaluate(req);
        assertEquals(RiskTier.TIER_3_HARD_HUMAN_GATE, res.getRiskTier());
        assertEquals(GateDecision.REQUIRE_HARD_HUMAN_CLICK_GATE, res.getDecision());
        assertEquals("POLICY-MARGIN-004", res.getPolicyRuleId());
    }

    @Test
    void driverPortalCannotExecuteBilling() {
        FreightWorkflowGuardrail req = FreightWorkflowGuardrail
                .builder(WorkflowDomain.EDI_210_BILLING, ActorRole.DRIVER)
                .build();

        RiskTierAssessment res = gate.evaluate(req);
        assertEquals(GateDecision.DENY_POLICY_VIOLATION, res.getDecision());
        assertEquals("POLICY-PORTAL-002", res.getPolicyRuleId());
    }

    @Test
    void unauthorizedOfficeScopeFailsClosed() {
        FreightWorkflowGuardrail req = FreightWorkflowGuardrail
                .builder(WorkflowDomain.DISPATCH_ASSIGNMENT, ActorRole.DISPATCHER)
                .officeScopeAuthorized(false)
                .build();

        RiskTierAssessment res = gate.evaluate(req);
        assertEquals(GateDecision.DENY_POLICY_VIOLATION, res.getDecision());
        assertEquals("POLICY-RBAC-001", res.getPolicyRuleId());
    }

    @Test
    void reversibleDispatchCommitRequiresConfirmAndUndo() {
        FreightWorkflowGuardrail req = FreightWorkflowGuardrail
                .builder(WorkflowDomain.DISPATCH_ASSIGNMENT, ActorRole.DISPATCHER)
                .dollarExposureUsd(new BigDecimal("900.00"))
                .affectsExternalParty(false)
                .reversibleWithinWindow(true)
                .build();

        RiskTierAssessment res = gate.evaluate(req);
        assertEquals(RiskTier.TIER_2_REVERSIBLE_COMMIT, res.getRiskTier());
        assertEquals(GateDecision.REQUIRE_CONFIRM_AND_UNDO, res.getDecision());
    }

    @Test
    void governancePostureScoreComputesExactTotal() {
        assertEquals(100, FreightAiPolicyGate.scoreGovernancePosture(true, true, true, true, true));
        assertEquals(60, FreightAiPolicyGate.scoreGovernancePosture(true, true, true, false, false));
        assertEquals(0, FreightAiPolicyGate.scoreGovernancePosture(false, false, false, false, false));
    }
}
