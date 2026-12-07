public class LimiteDeBombasAtingidoException extends Exception {
    public LimiteDeBombasAtingidoException(int limite) {
        super("Limite de bombas simultâneas atingido (" + limite + ").");
    }
}
