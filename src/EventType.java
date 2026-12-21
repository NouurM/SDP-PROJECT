public enum EventType {

    // Member events
    MEMBER_REGISTERED,
    POLICY_ATTACHED,

    // Loan events
    MATERIAL_BORROWED,
    MATERIAL_RETURNED,

    // Reservation events
    MATERIAL_RESERVED,
    RESERVATION_CANCELLED,
    RESERVATION_FULFILLED,

    // Library material events
    MATERIAL_ADDED,

    // Errors
    BORROW_ERROR,
    RETURN_ERROR,
    RESERVATION_ERROR,
    REGISTRATION_ERROR,
    POLICY_ERROR,
    INPUT_ERROR;

    public boolean isError() {
        return name().endsWith("_ERROR");
    }
}
