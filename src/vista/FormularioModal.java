package vista;

/** Conecta los botones declarados en un formulario con el ciclo de vida modal. */
interface FormularioModal {
    void conectarAcciones(Runnable aceptar, Runnable cancelar);
}
