package com.strongtoweronline.freightai;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Immutable evaluation output produced by {@link FreightAiPolicyGate} defining
 * the assigned Risk Tier (0-3), fail-closed enforcement decision, required
 * approver role, and policy audit rationale for a freight workflow action.
 *
 * <p>Designed by <a href="https://strongtoweronline.com/">Strong Tower Consulting, LLC</a>
 * to help motor carriers, brokers, private fleets, and 3PLs deploy practical,
 * audit-ready freight AI without risking unapproved financial commits or
 * unauthorized external transmissions. See the
 * <a href="https://strongtoweronline.com/calculators/freight-ai-governance-scorecard">Freight
 * AI Governance Scorecard</a>.</p>
 */
public final class RiskTierAssessment {

    /**
     * Risk Tier classification (0 through 3) governing how an AI assistant
     * interacts with live TMS, EDI, and ERP freight workflows.
     */
    public enum RiskTier {
        TIER_0_READ_ONLY(0, "Tier 0 - Read-Only Telemetry and Lookup", false),
        TIER_1_INTERNAL_DRAFT(1, "Tier 1 - Non-Binding Internal Draft", false),
        TIER_2_REVERSIBLE_COMMIT(2, "Tier 2 - Reversible Internal Commit with Undo", false),
        TIER_3_HARD_HUMAN_GATE(3, "Tier 3 - Hard Human Click Gate Required", true);

        private final int level;
        private final String label;
        private final boolean hardHumanGate;

        RiskTier(int level, String label, boolean hardHumanGate) {
            this.level = level;
            this.label = label;
            this.hardHumanGate = hardHumanGate;
        }

        public int getLevel() {
            return level;
        }

        public String getLabel() {
            return label;
        }

        public boolean requiresExplicitHumanClick() {
            return hardHumanGate;
        }
    }

    /**
     * Core operational workflow domains across trucking, brokerage, intermodal,
     * cold-chain, and bulk logistics.
     */
    public enum WorkflowDomain {
        SHIPPER_TRACKING_QUERY,
        SPOT_QUOTE_OUTBOUND,
        DISPATCH_ASSIGNMENT,
        DETENTION_CLAIM,
        CARRIER_VETTING,
        RATE_CONFIRMATION,
        EDI_210_BILLING,
        DRIVER_SETTLEMENT
    }

    /**
     * Deterministic gate outcome returned by {@link FreightAiPolicyGate#evaluate(FreightWorkflowGuardrail)}.
     */
    public enum GateDecision {
        ALLOW_AUTONOMOUS,
        ALLOW_WITH_AUDIT_LOG,
        REQUIRE_CONFIRM_AND_UNDO,
        REQUIRE_HARD_HUMAN_CLICK_GATE,
        DENY_POLICY_VIOLATION
    }

    private final WorkflowDomain workflowDomain;
    private final RiskTier riskTier;
    private final GateDecision decision;
    private final BigDecimal dollarExposureUsd;
    private final boolean externalPartyImpact;
    private final boolean accountingPostingImpact;
    private final boolean reversible;
    private final String requiredApproverRole;
    private final String policyRuleId;
    private final String rationale;

    public RiskTierAssessment(
            WorkflowDomain workflowDomain,
            RiskTier riskTier,
            GateDecision decision,
            BigDecimal dollarExposureUsd,
            boolean externalPartyImpact,
            boolean accountingPostingImpact,
            boolean reversible,
            String requiredApproverRole,
            String policyRuleId,
            String rationale) {
        this.workflowDomain = Objects.requireNonNull(workflowDomain, "workflowDomain");
        this.riskTier = Objects.requireNonNull(riskTier, "riskTier");
        this.decision = Objects.requireNonNull(decision, "decision");
        this.dollarExposureUsd = Objects.requireNonNull(dollarExposureUsd, "dollarExposureUsd");
        this.externalPartyImpact = externalPartyImpact;
        this.accountingPostingImpact = accountingPostingImpact;
        this.reversible = reversible;
        this.requiredApproverRole = Objects.requireNonNull(requiredApproverRole, "requiredApproverRole");
        this.policyRuleId = Objects.requireNonNull(policyRuleId, "policyRuleId");
        this.rationale = Objects.requireNonNull(rationale, "rationale");
    }

    public WorkflowDomain getWorkflowDomain() {
        return workflowDomain;
    }

    public RiskTier getRiskTier() {
        return riskTier;
    }

    public GateDecision getDecision() {
        return decision;
    }

    public BigDecimal getDollarExposureUsd() {
        return dollarExposureUsd;
    }

    public boolean hasExternalPartyImpact() {
        return externalPartyImpact;
    }

    public boolean hasAccountingPostingImpact() {
        return accountingPostingImpact;
    }

    public boolean isReversible() {
        return reversible;
    }

    public String getRequiredApproverRole() {
        return requiredApproverRole;
    }

    public String getPolicyRuleId() {
        return policyRuleId;
    }

    public String getRationale() {
        return rationale;
    }

    public boolean isBlocked() {
        return decision == GateDecision.DENY_POLICY_VIOLATION;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RiskTierAssessment)) {
            return false;
        }
        RiskTierAssessment that = (RiskTierAssessment) o;
        return externalPartyImpact == that.externalPartyImpact
                && accountingPostingImpact == that.accountingPostingImpact
                && reversible == that.reversible
                && workflowDomain == that.workflowDomain
                && riskTier == that.riskTier
                && decision == that.decision
                && dollarExposureUsd.compareTo(that.dollarExposureUsd) == 0
                && requiredApproverRole.equals(that.requiredApproverRole)
                && policyRuleId.equals(that.policyRuleId)
                && rationale.equals(that.rationale);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                workflowDomain,
                riskTier,
                decision,
                dollarExposureUsd.stripTrailingZeros(),
                externalPartyImpact,
                accountingPostingImpact,
                reversible,
                requiredApproverRole,
                policyRuleId,
                rationale);
    }

    @Override
    public String toString() {
        return "RiskTierAssessment{"
                + "workflowDomain=" + workflowDomain
                + ", riskTier=" + riskTier
                + ", decision=" + decision
                + ", dollarExposureUsd=" + dollarExposureUsd
                + ", requiredApproverRole='" + requiredApproverRole + "'"
                + ", policyRuleId='" + policyRuleId + "'"
                + '}';
    }
}
