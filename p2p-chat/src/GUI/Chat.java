package GUI;

import java.util.ArrayList;
//guarda el historial de la conversación mientras la app está abierta
public class Chat implements java.io.Serializable{
    private ArrayList<Mensaje> mensajes;
    private String persona1; // local
    private String persona2; // remoto

    public Chat(String persona1, String persona2) {
        this.persona1 = persona1;
        this.persona2 = persona2;
        mensajes = new ArrayList<Mensaje>();
    }
// funcion para añadir un nuevo mensaje al chat
    public Boolean addMensaje(String persona, String texto){

        //mensaje propio
        if(persona.equals(persona1)){
            mensajes.add(new Mensaje(1,texto));
            return true;
        }

        //mensaje del otro usuario
        if(persona.equals(persona2)){
            mensajes.add(new Mensaje(2,texto));
            return true;
        }
        return false;
    }
    //Devuelve la lista completa de mensajes del chat.
    public ArrayList<Mensaje> getMensajes() {
        return mensajes;
    }

    public String getPersona1() {
        return persona1;
    }

    public String getPersona2() {
        return persona2;
    }
}
