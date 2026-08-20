package exceptions;

public class DeliveryPersonUnavailableException extends Exception {
	private static final long serialVersionUID = 1L;

	public DeliveryPersonUnavailableException(String message) {
		super(message);
	}
}
