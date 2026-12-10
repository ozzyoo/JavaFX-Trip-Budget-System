package mis.javafxbmi;

public class TripBudget {
    public enum TripType {
        DOMESTIC("國內旅遊"),
        FOREIGN("國外旅遊");

        private final String label;

        TripType(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private final TripType tripType;
    private final int days;
    private final int people;
    private final double transportAndStay;
    private final double foodAndEntertainment;
    private final boolean reserveEnabled;

    public TripBudget(TripType tripType, int days, int people,
                      double transportAndStay, double foodAndEntertainment,
                      boolean reserveEnabled) {
        this.tripType = tripType;
        this.days = days;
        this.people = people;
        this.transportAndStay = transportAndStay;
        this.foodAndEntertainment = foodAndEntertainment;
        this.reserveEnabled = reserveEnabled;
    }

    public double getBaseTotalCost() {
        return transportAndStay + foodAndEntertainment;
    }

    public double getGrandTotalCost() {
        double base = getBaseTotalCost();
        return reserveEnabled ? base * 1.10 : base;
    }

    public double getPerPersonCost() {
        return getGrandTotalCost() / people;
    }

    public double getPerPersonDailyAverage() {
        return getPerPersonCost() / days;
    }

    public double getRecommendedDailyLimit() {
        return tripType == TripType.DOMESTIC ? 4000.0 : 6000.0;
    }

    public String getBudgetLevel() {
        double daily = getPerPersonDailyAverage();
        double economicalLimit = tripType == TripType.DOMESTIC ? 2500.0 : 3500.0;
        double moderateLimit = getRecommendedDailyLimit();

        if (daily <= economicalLimit) {
            return "經濟實惠";
        }
        if (daily <= moderateLimit) {
            return "適中";
        }
        return "豪華超支";
    }

    public boolean isOverBudget() {
        return getPerPersonDailyAverage() > getRecommendedDailyLimit();
    }

    public String getReport() {
        double baseTotal = getBaseTotalCost();
        double grandTotal = getGrandTotalCost();
        double reserveAmount = grandTotal - baseTotal;
        double perPerson = getPerPersonCost();
        double dailyAverage = getPerPersonDailyAverage();

        String overStatus = isOverBudget() ? "超支" : "在預算內";
        StringBuilder report = new StringBuilder();
        report.append("旅遊分帳明細\n");
        report.append("────────────────\n");
        report.append(String.format("旅遊地區：%s\n", tripType.getLabel()));
        report.append(String.format("旅遊天數：%d 天\n", days));
        report.append(String.format("參與人數：%d 人\n", people));
        report.append(String.format("交通住宿：NT$ %,.0f\n", transportAndStay));
        report.append(String.format("餐飲娛樂：NT$ %,.0f\n", foodAndEntertainment));
        report.append(String.format("基本總額：NT$ %,.0f\n", baseTotal));
        if (reserveEnabled) {
            report.append(String.format("預備金（10%%）：NT$ %,.0f\n", reserveAmount));
        }
        report.append(String.format("含預備金總額：NT$ %,.0f\n", grandTotal));
        report.append(String.format("每人平均：NT$ %,.0f\n", perPerson));
        report.append(String.format("每人每日平均：NT$ %,.0f\n", dailyAverage));
        report.append(String.format("每日建議上限：NT$ %,.0f\n", getRecommendedDailyLimit()));
        report.append(String.format("預算評估：%s（%s）\n\n", getBudgetLevel(), overStatus));
        report.append("理財建議\n");
        report.append("────────────────\n");
        report.append(getAdvice());
        return report.toString();
    }

    public String getAdvice() {
        StringBuilder advice = new StringBuilder();
        switch (getBudgetLevel()) {
            case "經濟實惠":
                advice.append("目前花費屬於經濟實惠等級。\n");
                advice.append("可保留預備金作為突發支出，並比較交通與住宿套裝方案。");
                break;
            case "適中":
                advice.append("目前花費屬於適中等級。\n");
                advice.append("建議先固定住宿與交通費，再以每日餐飲上限控制彈性消費。");
                break;
            default:
                advice.append("目前花費較高，建議檢視住宿等級、餐飲與娛樂項目。\n");
                advice.append("可調整免費景點、團體交通或提前預訂以降低單日支出。");
                break;
        }
        return advice.toString();
    }
}
