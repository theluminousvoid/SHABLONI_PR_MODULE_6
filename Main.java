public class Main {
    public static void main(String[] args) {
        ICostCalculationStrategy trainStrategy = new TrainStrategy(300, 100, 400);
        TravelContext context = new TravelContext(trainStrategy, 15.0, TravelClass.BUSINESS);
        context.setPassengers(2);
        context.setDiscount(0.1);
        System.out.println(context.calculateCost());

        context.setStrategy(new BusStrategy(40));
        System.out.println(context.calculateCost());
    }
}
enum TravelClass {
    ECONOMY,
    BUSINESS
}

interface ICostCalculationStrategy {
    double CostCalculation(double distance, TravelClass travelClass, int passengers, double discount);
}

class FlightStrategy implements ICostCalculationStrategy {
    private final double basePrice = 2000.0;
    private final double economyKm = 50.0;
    private final double businessKm = 150.0;

    @Override
    public double CostCalculation(double distance, TravelClass travelClass, int passengers, double discount) {
        double pricePerKm;

        if (travelClass == TravelClass.BUSINESS) {
            pricePerKm = businessKm;
        } else {
            pricePerKm = economyKm;
        }

        return (basePrice + distance * pricePerKm) * passengers * (1 - discount);
    }
}

class TrainStrategy implements ICostCalculationStrategy {
    private final double baseFare;
    private final double economyPricePerKm;
    private final double businessPricePerKm;

    public TrainStrategy(double baseFare, double economyPricePerKm, double businessPricePerKm) {
        this.baseFare = baseFare;
        this.economyPricePerKm = economyPricePerKm;
        this.businessPricePerKm = businessPricePerKm;
    }

    @Override
    public double CostCalculation(double distance, TravelClass travelClass, int passengers, double discount) {
        double pricePerKm;
        if (travelClass == TravelClass.BUSINESS) {
            pricePerKm = businessPricePerKm;
        } else {
            pricePerKm = economyPricePerKm;
        }
        return (baseFare + distance * pricePerKm) * passengers * (1 - discount);
    }
}

class BusStrategy implements ICostCalculationStrategy {
    private final double pricePerKm;
    public BusStrategy(double pricePerKm) {
        this.pricePerKm = pricePerKm;
    }
    @Override
    public double CostCalculation(double distanceKm, TravelClass travelClass, int passengers, double discount) {
        return distanceKm * pricePerKm * passengers * (1 - discount);
    }
}

class TravelContext {
    private ICostCalculationStrategy strategy;
    private double distanceKm;
    private TravelClass travelClass;
    private int passengers = 1;
    private double discount = 0.0;

    public TravelContext(ICostCalculationStrategy strategy, double distanceKm, TravelClass travelClass) {
        this.strategy = strategy;
        this.distanceKm = distanceKm;
        this.travelClass = travelClass;
    }

    public void setPassengers(int passengers) { this.passengers = passengers; }
    public void setDiscount(double discount) { this.discount = discount; }
    public void setStrategy(ICostCalculationStrategy strategy) { this.strategy = strategy; }

    public double calculateCost() {
        return strategy.CostCalculation(distanceKm, travelClass, passengers, discount);
    }
}
