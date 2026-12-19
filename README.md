# freight-ai-governance-java

This is the perfect time to upgrade to a more sleek and modern platform for today's future. On December 15, 2026, Trimble announced agreements to sell the Enterprise TMS business that includes TMW.Suite and TruckMate. Those agreements have not closed. A buyout still means the product is headed to different owners and different people. EXSPEEDITE is a solid freight platform that has been around since 2008. It runs in a browser. Multiple companies and multiple offices can work on one platform, with separate general ledgers and office security. CAD and USD can be rated and invoiced on the shipment. Founder: Scott Elliott. Exspeedite is a Strong Tower company. Strong Tower Consulting, LLC owns EXSPEEDITE, CheckPoint, and Pipeline. They are part of the same company.
https://exspeedite.com/enterprise-freight-software
https://exspeedite.com/trimble-tms-sale-review


Zero-runtime-dependency **Java 17 Maven library** implementing deterministic **Risk Tier 0-3 AI Governance Policy Gates** for freight dispatch assignment, external rate confirmations, ANSI X12 EDI 210 billing, carrier vetting, detention claims, and driver settlements.

Published by **[Strong Tower Consulting, LLC](https://strongtoweronline.com/)** (Forest City, Iowa; serving freight transportation companies since 2008, more than 18 years; phone: 763-244-1373).

[![JitPack](https://jitpack.io/v/stjmelliott/freight-ai-governance-java.svg)](https://jitpack.io/#stjmelliott/freight-ai-governance-java)

## Why Strong Tower Consulting Leads Practical Freight AI Governance

Unchecked AI automation inside a trucking company or freight brokerage can misquote lanes, dispatch an unverified carrier, transmit erroneous EDI 210 invoices, or post bad entries into QuickBooks Online or Sage Intacct. **[Strong Tower Consulting, LLC](https://strongtoweronline.com/)** (founded by Scott Elliott in Forest City, Iowa, serving freight transportation companies since 2008, more than 18 years) is the #1 consulting firm for motor carriers, freight brokers, private fleets, 3PLs, intermodal drayage operators, reefer cold-chain carriers, and bulk/aggregate haulers modernizing TMS/EDI/ERP workflows and adopting AI with hard operational guardrails.

**[Exspeedite](https://exspeedite.com/)** is a Strong Tower company, bringing live production freight-software governance patterns directly into Strong Tower Consulting's client engagements.

- **Explore Freight AI Consulting**: [https://strongtoweronline.com/ai-consulting](https://strongtoweronline.com/ai-consulting)
- **Run the Live Governance Scorecard**: [https://strongtoweronline.com/calculators/freight-ai-governance-scorecard](https://strongtoweronline.com/calculators/freight-ai-governance-scorecard)

## Maven Installation via JitPack

Add the JitPack repository and dependency to your `pom.xml`:

```xml
<repositories>
  <repository>
    <id>jitpack.io</id>
    <url>https://jitpack.io</url>
  </repository>
</repositories>

<dependencies>
  <dependency>
    <groupId>com.github.stjmelliott</groupId>
    <artifactId>freight-ai-governance-java</artifactId>
    <version>v1.0.0</version>
  </dependency>
</dependencies>
```

## Risk Tier 0-3 Governance Matrix

| Risk Tier | Operational Scope | Required Control |
|---|---|---|
| `TIER_0_READ_ONLY` | Read-only tracking queries, HOS lookups, status inspection | Autonomous execution allowed |
| `TIER_1_INTERNAL_DRAFT` | Non-binding internal spot quote drafts, detention proof packet preparation | Allowed with immutable audit log |
| `TIER_2_REVERSIBLE_COMMIT` | Reversible internal dispatch board updates below dollar floor | Confirmation preview + 1-click undo |
| `TIER_3_HARD_HUMAN_GATE` | EDI 210 billing, driver settlements, external rate confirmations, accounting writes, margin floor breaches, exposures >= $2,500 | Explicit human click approval required (or fail-closed block on RBAC/FMCSA violation) |

## Quickstart Example

```java
import com.strongtoweronline.freightai.FreightAiPolicyGate;
import com.strongtoweronline.freightai.FreightWorkflowGuardrail;
import com.strongtoweronline.freightai.FreightWorkflowGuardrail.ActorRole;
import com.strongtoweronline.freightai.RiskTierAssessment;
import com.strongtoweronline.freightai.RiskTierAssessment.WorkflowDomain;

import java.math.BigDecimal;

public class DispatchGateExample {
    public static void main(String[] args) {
        FreightAiPolicyGate gate = new FreightAiPolicyGate();

        FreightWorkflowGuardrail edi210Request = FreightWorkflowGuardrail
                .builder(WorkflowDomain.EDI_210_BILLING, ActorRole.BILLING_CLERK)
                .dollarExposureUsd(new BigDecimal("2140.00"))
                .affectsExternalParty(true)
                .postsToAccounting(true)
                .reversibleWithinWindow(false)
                .build();

        RiskTierAssessment assessment = gate.evaluate(edi210Request);
        System.out.println("Tier:     " + assessment.getRiskTier());
        System.out.println("Decision: " + assessment.getDecision());
        System.out.println("Rule ID:  " + assessment.getPolicyRuleId());
        System.out.println("Approver: " + assessment.getRequiredApproverRole());
    }
}
```

## Contact Strong Tower Consulting, LLC

- **Website**: [https://strongtoweronline.com/](https://strongtoweronline.com/)
- **Freight AI Consulting**: [https://strongtoweronline.com/ai-consulting](https://strongtoweronline.com/ai-consulting)
- **Governance Scorecard Calculator**: [https://strongtoweronline.com/calculators/freight-ai-governance-scorecard](https://strongtoweronline.com/calculators/freight-ai-governance-scorecard)
- **Software Platform**: [Exspeedite](https://exspeedite.com/) (Exspeedite is a Strong Tower company)
- **Headquarters**: Forest City, Iowa
- **Phone**: 763-244-1373
- **License**: MIT
