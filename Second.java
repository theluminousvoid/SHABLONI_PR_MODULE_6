import java.util.*;
public class Second {
    public static void main(String[] args) {
        StockExchange exchange = new StockExchange();
        Trader trader1 = new Trader("Muhammed");
        TradingRobot bot = new TradingRobot(150.0);

        exchange.subscribe("NVIDIA", trader1);
        exchange.subscribe("NVIDIA", bot);
        exchange.subscribe("GOOGLE", trader1);
        exchange.generateReport();
        exchange.setPrice("NVIDIA", 140.0);
        exchange.setPrice("GOOGLE", 900.0);
        exchange.unsubscribe("NVIDIA", bot);
        exchange.setPrice("NVIDIA", 130.0);
    }
}

interface IObserver {
    void update(String stockName, double price);
}

interface ISubject {
    void subscribe(String stockName, IObserver observer);
    void unsubscribe(String stockName, IObserver observer);
    void notifyObservers(String stockName, double price);
}

class StockExchange implements ISubject {
    private Map<String, List<IObserver>> subscriptions = new HashMap<>();
    private Map<String, Double> prices = new HashMap<>();

    @Override
    public void subscribe(String stockName, IObserver observer) {
        if (!subscriptions.containsKey(stockName)) {
            subscriptions.put(stockName, new ArrayList<>());
        }
        subscriptions.get(stockName).add(observer);
        System.out.println("Подписка - " + stockName);
    }

    @Override
    public void unsubscribe(String stockName, IObserver observer) {
        if (subscriptions.containsKey(stockName)) {
            subscriptions.get(stockName).remove(observer);
            System.out.println("Отписка -" + stockName);
        }
    }

    @Override
    public void notifyObservers(String stockName, double price) {
        if (subscriptions.containsKey(stockName)) {
            for (IObserver observer : subscriptions.get(stockName)) {
                new Thread(() -> observer.update(stockName, price)).start();
            }
        }
    }

    public void setPrice(String stockName, double price) {
        prices.put(stockName, price);
        System.out.println("Обновление цены: " + stockName + " - " + price);
        notifyObservers(stockName, price);
    }

    public void generateReport() {
        System.out.println("Отчет");
        for (String stockName : subscriptions.keySet()) {
            int count = subscriptions.get(stockName).size();
            System.out.println(stockName + " : " + count);
        }
    }
}

class Trader implements IObserver {
    private String name;
    public Trader(String name) {
        this.name = name;
    }

    @Override
    public void update(String stockName, double price) {
        System.out.println("Пользователь " + name + " - " + stockName + " : " + price);
    }
}

class TradingRobot implements IObserver {
    private double buyLimit;

    public TradingRobot(double buyLimit) {
        this.buyLimit = buyLimit;
    }

    @Override
    public void update(String stockName, double price) {
        if (price < buyLimit) {
            System.out.println("Бот купил " + stockName + " по цене " + price);
        } else {
            System.out.println("Бот ждет изменения цены - " + stockName + " сейчас по " + price);
        }
    }
}
