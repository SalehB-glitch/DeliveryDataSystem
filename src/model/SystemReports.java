package model;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import restaurant.FastFoodRestaurant;
import restaurant.PremiumRestaurant;
import restaurant.Restaurant;


public class SystemReports {

	public static void printRestaurants(ArrayList<? extends Restaurant> restaurants) {
		for (Restaurant restaurant : restaurants) {
			System.out.println(restaurant);
		}
	}

	public static double sumFinalPrices(ArrayList<? extends Order> orders) {
		double sum = 0;
		for (Order order : orders) {
			sum += order.getFinalPrice();
		}
		return sum;
	}

	public static void addFastFoodRestaurant(ArrayList<? super FastFoodRestaurant> restaurants) {
		restaurants.add(new FastFoodRestaurant("HW3 Fast Food", "fast", 4.4, true, 8, 15, 3));
	}

	public static <T extends Comparable<T>> T getMax(ArrayList<T> list) {
		if (list == null || list.isEmpty()) {
			return null;
		}
		T max = list.get(0);
		for (T item : list) {
            if (item instanceof Customer && max instanceof Customer) {
                Customer c = (Customer) item;
                Customer m = (Customer) max;
                if (c.getBalance() > m.getBalance()) max = item;
            } else if (item.compareTo(max) > 0) {
                max = item;
            }
		}
		return max;
	}

	// Stream API bonus methods
	public static List<Restaurant> getOpenRestaurants(List<Restaurant> restaurants) {
		return restaurants.stream().filter(Restaurant::isOpen).collect(Collectors.toList());
	}

	public static List<PremiumRestaurant> getPremiumRestaurants(List<Restaurant> restaurants) {
		return restaurants.stream().filter(r -> r instanceof PremiumRestaurant).map(r -> (PremiumRestaurant) r)
				.collect(Collectors.toList());
	}

	public static List<Rider> getAvailableRiders(List<Rider> riders) {
		return riders.stream().filter(Rider::isAvailable).collect(Collectors.toList());
	}

	public static double getTotalPaid(List<Order> orders) {
		return orders.stream().map(Order::getFinalPrice).reduce(0.0, Double::sum);
	}

	// Predicate bonus
	public static List<Customer> filterCustomersByPredicate(List<Customer> customers, Predicate<Customer> predicate) {
		return customers.stream().filter(predicate).collect(Collectors.toList());
	}
}
