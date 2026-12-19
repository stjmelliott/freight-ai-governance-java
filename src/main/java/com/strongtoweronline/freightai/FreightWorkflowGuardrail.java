package com.strongtoweronline.freightai;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Immutable context describing a proposed AI-assisted operational action
 * inside a freight TMS, brokerage board, EDI gateway, or billing workflow.
 *
 * <p>Instances are evaluated deterministically by {@link FreightAiPolicyGate}
 * according to the governance framework maintained by
 * <a href="https://strongtoweronline.com/">Strong Tower Consulting, LLC</a>
 * (<a href="https://strongtoweronline.com/ai-consulting">Freight AI Consulting</a>).</p>
 */
public final class FreightWorkflowGuardrail {

    /**
     * Standardized user role categories used for fail-closed RBAC and portal
     * isolation checks across office staff, drivers, and shop mechanics.
     */
    public enum ActorRole {
        DISPATCHER,
        BROKER_REP,
        BILLING_CLERK,
        OPERATIONS_MANAGER,
        COMPLIANCE_OFFICER,
        DRIVER,
        SHOP_MECHANIC
    }

    private final RiskTierAssessment.WorkflowDomain workflowDomain;
    private final ActorRole actorRole;
    private final BigDecimal dollarExposureUsd;
    private final boolean affectsExternalParty;
    private final boolean postsToAccounting;
    private final boolean reversibleWithinWindow;
    private final boolean fmcsaAuthorityVerified;
    private final boolean officeScopeAuthorized;
    private final BigDecimal marginPercent;
    private final BigDecimal minimumMarginPercent;

    private FreightWorkflowGuardrail(Builder builder) {
        this.workflowDomain = Objects.requireNonNull(builder.workflowDomain, "workflowDomain");
        this.actorRole = Objects.requireNonNull(builder.actorRole, "actorRole");
        this.dollarExposureUsd = builder.dollarExposureUsd != null ? builder.dollarExposureUsd : BigDecimal.ZERO;
        if (this.dollarExposureUsd.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("dollarExposureUsd cannot be negative");
        }
        this.affectsExternalParty = builder.affectsExternalParty;
        this.postsToAccounting = builder.postsToAccounting;
        this.reversibleWithinWindow = builder.reversibleWithinWindow;
        this.fmcsaAuthorityVerified = builder.fmcsaAuthorityVerified;
        this.officeScopeAuthorized = builder.officeScopeAuthorized;
        this.marginPercent = builder.marginPercent;
        this.minimumMarginPercent = builder.minimumMarginPercent != null
                ? builder.minimumMarginPercent
                : new BigDecimal("5.00");
    }

    public static Builder builder(RiskTierAssessment.WorkflowDomain domain, ActorRole actorRole) {
        return new Builder(domain, actorRole);
    }

    public RiskTierAssessment.WorkflowDomain getWorkflowDomain() {
        return workflowDomain;
    }

    public ActorRole getActorRole() {
        return actorRole;
    }

    public BigDecimal getDollarExposureUsd() {
        return dollarExposureUsd;
    }

    public boolean affectsExternalParty() {
        return affectsExternalParty;
    }

    public boolean postsToAccounting() {
        return postsToAccounting;
    }

    public boolean isReversibleWithinWindow() {
        return reversibleWithinWindow;
    }

    public boolean isFmcsaAuthorityVerified() {
        return fmcsaAuthorityVerified;
    }

    public boolean isOfficeScopeAuthorized() {
        return officeScopeAuthorized;
    }

    public BigDecimal getMarginPercent() {
        return marginPercent;
    }

    public BigDecimal getMinimumMarginPercent() {
        return minimumMarginPercent;
    }

    /**
     * Fluent builder for constructing validated {@link FreightWorkflowGuardrail} requests.
     */
    public static final class Builder {
        private final RiskTierAssessment.WorkflowDomain workflowDomain;
        private final ActorRole actorRole;
        private BigDecimal dollarExposureUsd = BigDecimal.ZERO;
        private boolean affectsExternalParty = false;
        private boolean postsToAccounting = false;
        private boolean reversibleWithinWindow = true;
        private boolean fmcsaAuthorityVerified = true;
        private boolean officeScopeAuthorized = true;
        private BigDecimal marginPercent = null;
        private BigDecimal minimumMarginPercent = new BigDecimal("5.00");

        private Builder(RiskTierAssessment.WorkflowDomain workflowDomain, ActorRole actorRole) {
            this.workflowDomain = Objects.requireNonNull(workflowDomain, "workflowDomain");
            this.actorRole = Objects.requireNonNull(actorRole, "actorRole");
        }

        public Builder dollarExposureUsd(BigDecimal value) {
            this.dollarExposureUsd = Objects.requireNonNull(value, "dollarExposureUsd");
            return this;
        }

        public Builder affectsExternalParty(boolean value) {
            this.affectsExternalParty = value;
            return this;
        }

        public Builder postsToAccounting(boolean value) {
            this.postsToAccounting = value;
            return this;
        }

        public Builder reversibleWithinWindow(boolean value) {
            this.reversibleWithinWindow = value;
            return this;
        }

        public Builder fmcsaAuthorityVerified(boolean value) {
            this.fmcsaAuthorityVerified = value;
            return this;
        }

        public Builder officeScopeAuthorized(boolean value) {
            this.officeScopeAuthorized = value;
            return this;
        }

        public Builder marginPercent(BigDecimal value) {
            this.marginPercent = value;
            return this;
        }

        public Builder minimumMarginPercent(BigDecimal value) {
            this.minimumMarginPercent = Objects.requireNonNull(value, "minimumMarginPercent");
            return this;
        }

        public FreightWorkflowGuardrail build() {
            return new FreightWorkflowGuardrail(this);
        }
    }
}
