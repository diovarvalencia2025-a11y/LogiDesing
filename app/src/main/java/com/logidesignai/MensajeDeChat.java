package com.logidesignai;

// Clase que representa un mensaje dentro de un chat
public class MensajeDeChat {
    // Constantes para identificar si el mensaje es del usuario o de la IA
    public static final int TIPO_USUARIO = 1;
    public static final int TIPO_IA = 2;

    // Identificador único del mensaje
    private long id = 0;
    // Identificador de la conversación a la que pertenece el mensaje
    private long idDeConversacion = 0;
    // Texto del mensaje
    private String texto;
    // Tipo de mensaje (usuario o IA)
    private int tipo;
    // Marca de tiempo del mensaje, por defecto es el momento de creación
    private long marcaDeTiempo = System.currentTimeMillis();
    // Indica si el sitio web está listo
    private boolean webLista = false;
    // Nicho del negocio asociado al mensaje
    private String nicho;
    // Nombre del negocio
    private String nombreDelNegocio;
    // Número telefónico del negocio
    private String telefono;
    // Dirección física del negocio
    private String direccion;
    // Servicios que ofrece el negocio
    private String servicios;
    // URI de la imagen asociada con el mensaje o negocio
    private String uriDeImagen;

    /**
     * Constructor para crear un mensaje con texto y tipo
     * @param text Texto del mensaje
     * @param type Tipo del mensaje (usuario o IA)
     */
    public MensajeDeChat(String texto, int tipo) {
        this.texto = texto;
        this.tipo = tipo;
        this.marcaDeTiempo = System.currentTimeMillis();
    }

    /**
     * Constructor para crear un mensaje con id de conversación, texto y tipo
     * @param conversationId Identificador de la conversación
     * @param text Texto del mensaje
     * @param type Tipo del mensaje (usuario o IA)
     */
    public MensajeDeChat(long idDeConversacion, String texto, int tipo) {
        this.idDeConversacion = idDeConversacion;
        this.texto = texto;
        this.tipo = tipo;
        this.marcaDeTiempo = System.currentTimeMillis();
    }

    // Getters y setters para acceder y modificar los atributos privados

    public long obtenerId() {
        return id;
    }

    public void asignarId(long id) {
        this.id = id;
    }

    public long obtenerIdDeConversacion() {
        return idDeConversacion;
    }

    public void asignarIdDeConversacion(long idDeConversacion) {
        this.idDeConversacion = idDeConversacion;
    }

    public long obtenerMarcaDeTiempo() {
        return marcaDeTiempo;
    }

    public void asignarMarcaDeTiempo(long marcaDeTiempo) {
        this.marcaDeTiempo = marcaDeTiempo;
    }

    public boolean estaListaLaWeb() {
        return webLista;
    }

    public void marcarWebLista(boolean estaLista) {
        webLista = estaLista;
    }

    public String obtenerNicho() {
        return nicho;
    }

    public void asignarNicho(String nicho) {
        this.nicho = nicho;
    }

    public String obtenerNombreDelNegocio() {
        return nombreDelNegocio;
    }

    public void asignarNombreDelNegocio(String nombreDelNegocio) {
        this.nombreDelNegocio = nombreDelNegocio;
    }

    public String obtenerTelefono() {
        return telefono;
    }

    public void asignarTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String obtenerDireccion() {
        return direccion;
    }

    public void asignarDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String obtenerServicios() {
        return servicios;
    }

    public void asignarServicios(String servicios) {
        this.servicios = servicios;
    }

    public String obtenerTexto() {
        return texto;
    }

    public void asignarTexto(String texto) {
        this.texto = texto;
    }

    public int obtenerTipo() {
        return tipo;
    }

    public void asignarTipo(int tipo) {
        this.tipo = tipo;
    }

    public String obtenerUriDeImagen() {
        return uriDeImagen;
    }

    public void asignarUriDeImagen(String uriDeImagen) {
        this.uriDeImagen = uriDeImagen;
    }

}
