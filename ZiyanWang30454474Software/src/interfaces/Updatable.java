package interfaces;

/**
 * Interface defining the contract for updatable entities.
 * Classes implementing this interface support field-level updates
 * and self-validation, enabling a consistent update mechanism
 * across different entity types (Customer, Waybill, etc.).
 *
 * Supports the Open/Closed Principle: new updatable fields can be
 * added by modifying implementations without changing this contract.
 */
public interface Updatable {

    /**
     * Updates a specific field of the entity with the given value.
     * Implementations are responsible for validating the field name
     * and the provided value before applying the change.
     *
     * @param field    the name of the field to update (e.g., "customerName")
     * @param newValue the new value as a String; implementations handle parsing
     * @return true if the update was applied successfully, false otherwise
     */
    boolean update(String field, String newValue);

    /**
     * Validates that the entity's current state meets business rules.
     * Should be called before persisting or using the entity.
     *
     * @return true if all required fields are valid, false otherwise
     */
    boolean validate();
}
