package model;

/** INHERITANCE + POLYMORPHISM: the Monthly membership plan. */
public class MonthlyPlan extends MembershipPlan {

    @Override public String getCode()        { return "MONTHLY"; }
    @Override public String getDisplayName() { return "Monthly"; }
    @Override public int getDurationDays()   { return 30; }
    @Override public String getDurationText(){ return "1 month"; }
    @Override public String getDescription() { return "Flexible month-to-month access"; }
}
