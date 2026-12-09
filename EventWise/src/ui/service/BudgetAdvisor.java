package ui.service;

import ui.exception.EventNotFoundException;
import ui.exception.InvalidDateException;
import ui.model.*;
import java.text.DecimalFormat;

/**
 * AI Budget Advisor (rule-based decision support). For one event it combines:
 *   1. overall budget usage (OK / WARNING / CRITICAL / OVER),
 *   2. burn rate versus how close the event date is,
 *   3. each expense category versus its suggested limit (benchmark % x available funds),
 *   4. missing income (no sponsorship / ticket sales),
 * and produces a risk level plus concrete cost-reduction advice with amounts.
 */
public class BudgetAdvisor {
    private final EventManager manager;
    private final DecimalFormat money = new DecimalFormat("#,##0.00");
    private final DecimalFormat pct = new DecimalFormat("0");

    public BudgetAdvisor(EventManager manager) {
        this.manager = manager;
    }

    public AdvisorReport analyze(int eventId) throws EventNotFoundException {
        AdvisorReport report = new AdvisorReport();
        Event ev = manager.findEvent(eventId);

        double income = manager.getTotalIncome(eventId);
        double expenses = manager.getTotalExpenses(eventId);
        double remaining = manager.getRemainingFunds(eventId);
        double ratio = manager.getBudgetUsedRatio(eventId);
        String status = manager.getBudgetStatus(eventId);
        String used = pct.format(ratio * 100);

        if (expenses == 0) {
            report.add("INFO", "No expenses recorded yet. Add expenses so the advisor can analyse spending.");
            if (income == 0)
                report.add("INFO", "No income recorded either. Sponsorships and ticket sales will increase your available funds.");
            return report;
        }

        // Signal 1: overall budget usage
        if (status.equals("OVER")) {
            report.add("HIGH", "OVERSPENDING: expenses exceed available funds by RM" + money.format(-remaining) + ".");
        } else if (status.equals("CRITICAL")) {
            report.add("HIGH", "Budget almost exhausted: " + used + "% used, only RM" + money.format(remaining) + " left.");
        } else if (status.equals("WARNING")) {
            report.add("MEDIUM", "Warning: " + used + "% of available funds used. RM" + money.format(remaining) + " remaining.");
        }

        // Signal 2: burn rate versus event date
        try {
            long days = EventManager.daysUntil(ev.getEventDate());
            if (days >= 0 && days <= 14 && ratio >= 0.60 && status.equals("OK")) {
                report.add("MEDIUM", used + "% spent with only " + days + " day(s) to the event. Review remaining purchases carefully.");
            }
        } catch (InvalidDateException e) {
            // date was validated when the event was saved
        }

        // Signal 3: each category versus its suggested limit
        Category[] cats = manager.getCategories("EXPENSE");
        String largestOver = null;
        double largestOverBy = 0;
        double totalExcess = 0;
        String largestName = null;
        double largestSpent = 0;
        for (int i = 0; i < cats.length; i++) {
            String name = cats[i].getName();
            double spent = manager.getSpentInCategory(eventId, name);
            double limit = manager.getCategoryLimit(eventId, name);
            if (spent > largestSpent) { largestSpent = spent; largestName = name; }
            String cs = manager.getCategoryStatus(eventId, name);
            if (cs.equals("OVER")) {
                double excess = spent - limit;
                totalExcess += excess;
                if (excess > largestOverBy) { largestOverBy = excess; largestOver = name; }
                report.add("MEDIUM", name + " is over its suggested limit (RM" + money.format(spent) + " spent, limit RM"
                        + money.format(limit) + "). Reduce it by about RM" + money.format(excess) + ".");
            } else if (cs.equals("NEAR")) {
                report.add("INFO", name + " has used " + pct.format(manager.getCategoryUsedPercent(eventId, name))
                        + "% of its suggested limit (RM" + money.format(limit) + ").");
            }
        }

        // Signal 4 + recommendations
        if (remaining < 0) {
            String start = largestOver != null
                    ? largestOver + " (RM" + money.format(largestOverBy) + " over its limit)"
                    : largestName + " (your largest cost at RM" + money.format(largestSpent) + ")";
            report.add("HIGH", "To break even, cut at least RM" + money.format(-remaining) + ". Start with " + start + ".");
        } else if (totalExcess > 0) {
            report.add("INFO", "Bringing over-limit categories back to their limits would free up RM" + money.format(totalExcess) + ".");
        } else if (!status.equals("OK") && largestName != null) {
            report.add("INFO", "Cost-saving tip: trimming " + largestName + " by 10% would save about RM"
                    + money.format(largestSpent * 0.10) + ".");
        }

        if (income == 0 && ratio >= 0.50)
            report.add("INFO", "No income recorded. Sponsorships or ticket sales would ease the pressure on your budget.");

        if (report.getRiskLevel().equals("LOW"))
            report.addFirst("OK", "Budget is healthy: " + used + "% of available funds used, RM"
                    + money.format(remaining) + " remaining.");

        return report;
    }
}
