package es.safareyes.coffestation.exception;

// se lanza en el login cuando el usuario no existe o la contraseña no es la suya.
// GlobalExceptionHandler la convierte en un 401. El mensaje es el mismo en los dos casos
// para no dar pistas de qué usuarios existen.
public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException() {
        super("Usuario o contraseña incorrectos");
    }
}
