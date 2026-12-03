package model;

/**
 * ABSTRACTION: describes what every membership plan must provide.
 * POLYMORPHISM: each plan class returns its own duration and texts, so the
 * rest of the program (booking page, DAO, dashboard filter) never needs
 * an if/switch on the plan name.
 */
public abstract class MembershipPlan {

    /** Every plan the gym sells, in the order shown on screen. */
    private static final MembershipPlan[] PLANS = {
        new AnnualPlan(), new QuarterlyPlan(), new MonthlyPlan(), new TwoWeekPlan()
    };

    /** Value stored in users.membership_type, e.g. "ANNUAL". */
    public abstract String getCode();

    /** Name shown on screen, e.g. "Annual". */
    public abstract String getDisplayName();

    /** How many days the plan lasts. */
    public abstract int getDurationDays();

    /** Short duration text, e.g. "12 months". */
    public abstract String getDurationText();

    /** One-line description shown on the plan card. */
    public abstract String getDescription();

    public static MembershipPlan[] all() {
        return PLANS.clone();
    }

    /** Finds a plan by its database code. Returns null for "NONE", null or unknown codes. */
    public static MembershipPlan fromCode(String code) {
        if (code != null) {
            for (MembershipPlan plan : PLANS) {
                if (plan.getCode().equalsIgnoreCase(code.trim())) {
                    return plan;
                }
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}
