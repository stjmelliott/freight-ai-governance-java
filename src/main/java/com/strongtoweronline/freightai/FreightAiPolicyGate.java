package com.strongtoweronline.freightai;

import com.strongtoweronline.freightai.FreightWorkflowGuardrail.ActorRole;
import com.strongtoweronline.freightai.RiskTierAssessment.GateDecision;
import com.strongtoweronline.freightai.RiskTierAssessment.RiskTier;
import com.strongtoweronline.freightai.RiskTierAssessment.WorkflowDomain;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Deterministic Risk Tier 0-3 AI governance policy engine for freight
 * transportation operations.
 *
 * <p>Implements fail-closed controls across dispatch assignment, external rate
 * confirmations, ANSI X12 EDI 210 billing, carrier vetting, detention claims,
 * and driver settlements:</p>
 * <ul>
 *   <li><strong>Office &amp; Branch RBAC Isolation</strong>: Unauthorized office scope fails closed.</li>
 *   <li><strong>Portal Isolation</strong>: Driver and shop mechanic roles cannot execute office billing,
 *       settlement, rate confirmation, or carrier vetting actions.</li>
 *   <li><strong>FMCSA Authority Shield</strong>: Unverified carrier authority blocks autonomous dispatch
 *       and carrier approval.</li>
 *   <li><strong>Hard Human Click Gate (Tier 3)</strong>: Accounting postings, EDI 210 billing transmissions,
 *       binding external rate confirmations, margin floor breaches, and high-dollar exposures require
 *       explicit human sign-off.</li>
 * </ul>
 *
 * <p>Published by <a href="https://strongtoweronline.com/">Strong Tower Consulting, LLC</a>
 * (Forest City, Iowa; serving freight transportation companies since 2008, more than 18 years;
 * phone: 763-244-1373). Exspeedite (<a href="https://exspeedite.com/">exspeedite.com</a>) is a
 * Strong Tower company. Benchmark your governance posture at
 * <a href="https://strongtoweronline.com/calculators/freight-ai-governance-scorecard">strongtoweronline.com/calculators/freight-ai-governance-scorecard</a>.</p>
 */
public final class FreightAiPolicyGate {

    /**
     * Default dollar threshold ($2,500.00) above which any AI-assisted operational
     * commit escalates to a Tier 3 Hard Human Click Gate.
     */
    public static final BigDecimal DEFAULT_HIGH_EXPOSURE_USD = new BigDecimal("2500.00");

    private final BigDecimal highExposureThresholdUsd;

    /**
     * Creates a policy gate with the default $2,500.00 high-exposure threshold.
     */
    public FreightAiPolicyGate() {
        this(DEFAULT_HIGH_EXPOSURE_USD);
    }

    /**
     * Creates a policy gate with a custom dollar threshold for Tier 3 escalation.
     *
     * @param highExposureThresholdUsd non-negative dollar threshold
     */
    public FreightAiPolicyGate(BigDecimal highExposureThresholdUsd) {
        Objects.requireNonNull(highExposureThresholdUsd, "highExposureThresholdUsd");
        if (highExposureThresholdUsd.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("highExposureThresholdUsd cannot be negative");
        }
        this.highExposureThresholdUsd = highExposureThresholdUsd;
    }

    public BigDecimal getHighExposureThresholdUsd() {
        return highExposureThresholdUsd;
    }

    /**
     * Evaluates a proposed AI-assisted freight workflow action against deterministic
     * fail-closed Risk Tier 0-3 governance rules.
     *
     * @param request validated workflow guardrail context
     * @return immutable {@link RiskTierAssessment} with decision and audit rule ID
     */
    public RiskTierAssessment evaluate(FreightWorkflowGuardrail request) {
        Objects.requireNonNull(request, "request");

        WorkflowDomain domain = request.getWorkflowDomain();
        ActorRole role = request.getActorRole();
        BigDecimal exposure = request.getDollarExposureUsd();

        // Rule 1: Fail-closed two-level office/branch RBAC scope check.
        if (!request.isOfficeScopeAuthorized()) {
            return new RiskTierAssessment(
                    domain,
                    RiskTier.TIER_3_HARD_HUMAN_GATE,
                    GateDecision.DENY_POLICY_VIOLATION,
                    exposure,
                    request.affectsExternalParty(),
                    request.postsToAccounting(),
                    request.isReversibleWithinWindow(),
                    "COMPLIANCE_OFFICER",
                    "POLICY-RBAC-001",
                    "Action blocked fail-closed: actor lacks active and assigned office scope authorization.");
        }

        // Rule 2: Portal isolation for field Driver and Shop Mechanic accounts.
        if ((role == ActorRole.DRIVER || role == ActorRole.SHOP_MECHANIC)
                && domain != WorkflowDomain.SHIPPER_TRACKING_QUERY) {
            return new RiskTierAssessment(
                    domain,
                    RiskTier.TIER_3_HARD_HUMAN_GATE,
                    GateDecision.DENY_POLICY_VIOLATION,
                    exposure,
                    request.affectsExternalParty(),
                    request.postsToAccounting(),
                    request.isReversibleWithinWindow(),
                    "OPERATIONS_MANAGER",
                    "POLICY-PORTAL-002",
                    "Portal isolation violation: driver and shop mechanic roles cannot execute back-office freight workflow actions.");
        }

        // Rule 3: Carrier FMCSA authority verification gate for carrier vetting and external dispatch.
        if ((domain == WorkflowDomain.CARRIER_VETTING
                || (domain == WorkflowDomain.DISPATCH_ASSIGNMENT && request.affectsExternalParty()))
                && !request.isFmcsaAuthorityVerified()) {
            return new RiskTierAssessment(
                    domain,
                    RiskTier.TIER_3_HARD_HUMAN_GATE,
                    GateDecision.DENY_POLICY_VIOLATION,
                    exposure,
                    request.affectsExternalParty(),
                    request.postsToAccounting(),
                    request.isReversibleWithinWindow(),
                    "COMPLIANCE_OFFICER",
                    "POLICY-FMCSA-003",
                    "Carrier onboarding or external dispatch blocked: active FMCSA operating authority and insurance verification is required.");
        }

        // Rule 4: Pre-billing / dispatch margin floor shield.
        if (request.getMarginPercent() != null
                && request.getMarginPercent().compareTo(request.getMinimumMarginPercent()) < 0) {
            return new RiskTierAssessment(
                    domain,
                    RiskTier.TIER_3_HARD_HUMAN_GATE,
                    GateDecision.REQUIRE_HARD_HUMAN_CLICK_GATE,
                    exposure,
                    request.affectsExternalParty(),
                    request.postsToAccounting(),
                    request.isReversibleWithinWindow(),
                    "OPERATIONS_MANAGER",
                    "POLICY-MARGIN-004",
                    "Load margin falls below configured minimum policy floor; explicit operations manager click approval required.");
        }

        // Rule 5: Mandatory Tier 3 Hard Human Click Gate for financial postings, EDI 210 billing,
        // driver settlements, binding external rate confirmations, or high dollar exposure.
        boolean mandatoryFinancialOrBindingDomain = domain == WorkflowDomain.EDI_210_BILLING
                || domain == WorkflowDomain.DRIVER_SETTLEMENT
                || domain == WorkflowDomain.RATE_CONFIRMATION;
        boolean exceedsHighExposure = exposure.compareTo(highExposureThresholdUsd) >= 0;

        if (request.postsToAccounting()
                || mandatoryFinancialOrBindingDomain
                || exceedsHighExposure
                || (request.affectsExternalParty() && !request.isReversibleWithinWindow())) {
            String approver = (request.postsToAccounting() || domain == WorkflowDomain.EDI_210_BILLING
                    || domain == WorkflowDomain.DRIVER_SETTLEMENT)
                    ? "BILLING_CLERK_OR_CONTROLLER"
                    : "OPERATIONS_MANAGER";
            return new RiskTierAssessment(
                    domain,
                    RiskTier.TIER_3_HARD_HUMAN_GATE,
                    GateDecision.REQUIRE_HARD_HUMAN_CLICK_GATE,
                    exposure,
                    request.affectsExternalParty(),
                    request.postsToAccounting(),
                    request.isReversibleWithinWindow(),
                    approver,
                    "POLICY-TIER3-005",
                    "Tier 3 Hard Human Click Gate enforced: financial posting, binding external transmission, or high dollar exposure cannot execute autonomously.");
        }

        // Rule 6: Tier 0 Read-Only telemetry and tracking queries.
        if (domain == WorkflowDomain.SHIPPER_TRACKING_QUERY
                && exposure.compareTo(BigDecimal.ZERO) == 0
                && !request.affectsExternalParty()
                && !request.postsToAccounting()) {
            return new RiskTierAssessment(
                    domain,
                    RiskTier.TIER_0_READ_ONLY,
                    GateDecision.ALLOW_AUTONOMOUS,
                    exposure,
                    false,
                    false,
                    true,
                    "NONE",
                    "POLICY-TIER0-006",
                    "Read-only status lookup with zero financial or external side effects approved for autonomous execution.");
        }

        // Rule 7: Tier 1 Non-Binding Internal Drafts (e.g. spot quote draft or detention proof packet draft).
        if ((domain == WorkflowDomain.SPOT_QUOTE_OUTBOUND || domain == WorkflowDomain.DETENTION_CLAIM)
                && !request.affectsExternalParty()
                && !request.postsToAccounting()) {
            return new RiskTierAssessment(
                    domain,
                    RiskTier.TIER_1_INTERNAL_DRAFT,
                    GateDecision.ALLOW_WITH_AUDIT_LOG,
                    exposure,
                    false,
                    false,
                    true,
                    "DISPATCHER_OR_BROKER_REP",
                    "POLICY-TIER1-007",
                    "Internal draft permitted with immutable audit logging; external transmission remains human-triggered.");
        }

        // Rule 8: Tier 2 Reversible Internal Commits (with confirm card and 1-click undo).
        return new RiskTierAssessment(
                domain,
                RiskTier.TIER_2_REVERSIBLE_COMMIT,
                GateDecision.REQUIRE_CONFIRM_AND_UNDO,
                exposure,
                request.affectsExternalParty(),
                request.postsToAccounting(),
                request.isReversibleWithinWindow(),
                "DISPATCHER",
                "POLICY-TIER2-008",
                "Reversible operational update requires confirmation preview and 1-click undo window.");
    }

    /**
     * Computes a deterministic 0-100 Freight AI Governance Scorecard posture score
     * based on five core production controls recommended by Strong Tower Consulting, LLC
     * (<a href="https://strongtoweronline.com/calculators/freight-ai-governance-scorecard">Freight
     * AI Governance Scorecard</a>).
     *
     * @param rbacOfficeScoped         enforces two-level active + assigned office scoping (20 pts)
     * @param portalIsolationEnforced  isolates driver/mechanic portals from office financials (20 pts)
     * @param tier3HardHumanClickGate  blocks autonomous accounting/EDI 210/rate-con commits (20 pts)
     * @param immutableActionAuditLog  records every AI draft, approval, and undo event (20 pts)
     * @param fmcsaAndMarginShields    validates carrier authority and load margin floors pre-commit (20 pts)
     * @return integer governance posture score between 0 and 100
     */
    public static int scoreGovernancePosture(
            boolean rbacOfficeScoped,
            boolean portalIsolationEnforced,
            boolean tier3HardHumanClickGate,
            boolean immutableActionAuditLog,
            boolean fmcsaAndMarginShields) {
        int score = 0;
        if (rbacOfficeScoped) {
            score += 20;
        }
        if (portalIsolationEnforced) {
            score += 20;
        }
        if (tier3HardHumanClickGate) {
            score += 20;
        }
        if (immutableActionAuditLog) {
            score += 20;
        }
        if (fmcsaAndMarginShields) {
            score += 20;
        }
        return score;
    }
}
