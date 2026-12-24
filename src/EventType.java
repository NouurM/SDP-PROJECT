public enum EventType {

    // Member events
    MEMBER_REGISTERED,
    POLICY_ATTACHED,

    // Loan events (spelled the way the restored state classes use them)
    Material_BORROWED,
    Material_RETURNED,

    // Reservation events
    Material_RESERVED,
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
