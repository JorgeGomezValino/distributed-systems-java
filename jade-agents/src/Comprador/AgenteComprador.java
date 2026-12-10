package Comprador;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour; // Clase para definir comportamientos cíclicos.
import jade.domain.DFService; // Servicio de "páginas amarillas" de JADE para registrar agentes.
import jade.domain.FIPAAgentManagement.DFAgentDescription; // Descripción del agente en el servicio de páginas amarillas.
import jade.domain.FIPAAgentManagement.ServiceDescription; // Descripción del servicio proporcionado o buscado por un agente.
import jade.domain.FIPAException; // Excepción generada por el servicio de páginas amarillas.
import jade.lang.acl.ACLMessage; // Clase para enviar y recibir mensajes en JADE.
import jade.lang.acl.MessageTemplate; // Plantilla para filtrar mensajes por tipo.
import java.util.ArrayList; // Clase para trabajar con listas.
import java.util.HashMap; // Clase para trabajar con estructuras clave-valor (hashmaps).

public class AgenteComprador extends Agent {

    private HashMap<String, Float> librosDeseados; // libros que desea el comprador: clave (título), valor (precio máximo).
    private InterfazComprador interfazComprador; // interfaz gráfica para interactuar con el comprador.

    public HashMap<String, Float> getLibrosDeseados() {
        return librosDeseados;
    }

    @Override
    protected void setup() {

        // se inicializa la lista de libros deseados como un HashMap.
        this.librosDeseados = new HashMap<>();

        // se crea la interfaz gráfica para el agente comprador.
        interfazComprador = new InterfazComprador(this);
        interfazComprador.setTitle(getLocalName());

        // se registra al agente comprador en las "páginas amarillas" de JADE.
        registrarComprador();

        // se añaden los comportamientos al agente.
        addBehaviour(new ComportamientoEntrarSubasta(this, interfazComprador)); // participación en subastas.
        addBehaviour(new ComportamientoActualizarSubasta(this, interfazComprador)); // actualización de datos de subastas.
        addBehaviour(new ComportamientoGanarSubasta()); // comportamiento para gestionar el resultado de ganar una subasta.
    }

    // método para registrar al agente en las páginas amarillas
    private void registrarComprador() {

        // descripción del agente comprador.
        DFAgentDescription descripcionAgente = new DFAgentDescription();
        descripcionAgente.setName(this.getAID()); // asocia el nombre del agente.

        // descripción del servicio proporcionado por el comprador.
        ServiceDescription descripcionServicio = new ServiceDescription();
        descripcionServicio.setType("book-buying"); // tipo de servicio.
        descripcionServicio.setName("JADE-book-auction"); // nombre del servicio.
        descripcionAgente.addServices(descripcionServicio); // se añade el servicio a la descripción del agente.

        try {
            // se registra el agente en las páginas amarillas.
            DFService.register(this, descripcionAgente);
            System.out.println("[" + getLocalName() + "] registrado en las páginas amarillas.");
        } catch (FIPAException fe) {
            fe.printStackTrace();
        }
    }

    // metodo que desregistra al agente de las páginas amarillas, se ejecuta cuando éste se detiene
    @Override
    protected void takeDown() {
        try {
            DFService.deregister(this); // desregistra al agente.
        } catch (FIPAException fe) {
            fe.printStackTrace();
        }
        System.out.println("[" + getAID().getName() + "] ha terminado.");
    }


    // método para añadir un libro a la lista de deseados por el comprador
    public boolean anadirLibroDeseado(String titulo, float precioMax) {
        if (!librosDeseados.containsKey(titulo)) {
            librosDeseados.put(titulo, precioMax); // se añade el libro a la lista.
            interfazComprador.actualizarLista(); // se actualiza la lista en la interfaz gráfica.
            return true;
        }
        return false; // devuelve false si el libro ya estaba en la lista.
    }


    // define el comportamiento de un comprador al participar en una subasta
    private class ComportamientoEntrarSubasta extends CyclicBehaviour {
        private final AgenteComprador comprador;
        private final InterfazComprador interfaz;
        private final ArrayList<Integer> subastasParticipadas; // lista de subastas en las que ya se participó.

        public ComportamientoEntrarSubasta(AgenteComprador comprador, InterfazComprador interfaz) {
            this.comprador = comprador;
            this.interfaz = interfaz;
            this.subastasParticipadas = new ArrayList<>();
        }

        @Override
        public void action() {

            // plantilla para filtrar mensajes de tipo call for proposal
            MessageTemplate mt = MessageTemplate.MatchPerformative(ACLMessage.CFP);
            ACLMessage mensaje = myAgent.receive(mt); // se recibe el mensaje del vendedor.

            if (mensaje != null) {
                // se procesa el contenido del mensaje.
                String[] contenido = mensaje.getContent().split("-");
                int idSubasta = Integer.parseInt(contenido[0]); // id de la subasta.
                String tituloLibro = contenido[1]; // título del libro.
                float precioLibro = Float.parseFloat(contenido[2]); // precio ofertado.
                String ganadorActual = contenido[3]; // ganador actual.

                // responde al vendedor según las condiciones.
                ACLMessage respuesta = mensaje.createReply();
                respuesta.setInReplyTo(mensaje.getReplyWith()); // se vincula la respuesta con el mensaje original.

                // si el libro está en la lista de deseados y el precio es aceptable.
                if (comprador.getLibrosDeseados().containsKey(tituloLibro) &&
                        precioLibro <= comprador.getLibrosDeseados().get(tituloLibro)) {
                    if (!subastasParticipadas.contains(idSubasta)) {
                        subastasParticipadas.add(idSubasta); // se marca esta subasta como participada.
                    }
                    respuesta.setPerformative(ACLMessage.PROPOSE); // se entra en la subasta.
                    System.out.println("[" + getLocalName() + "] quiere participar en la subasta de " + tituloLibro);
                    myAgent.send(respuesta); // se envía la respuesta al vendedor.
                } else {
                    // no participa en la subasta.
                    System.out.println("[" + getLocalName() + "] no está interesado en " + tituloLibro);
                }
            } else {
                block(); // se bloquea hasta recibir nuevos mensajes.
            }
        }
    }

    // sirve para actualizar los datos de una subasta
    private class ComportamientoActualizarSubasta extends CyclicBehaviour {
        private final AgenteComprador comprador;
        private final InterfazComprador interfaz;

        public ComportamientoActualizarSubasta(AgenteComprador comprador, InterfazComprador interfaz) {
            this.comprador = comprador;
            this.interfaz = interfaz;
        }

        @Override
        public void action() {

            // se filtran los mensajes de tipo ACCEPT_PROPOSAL y REJECT_PROPOSAL.
            MessageTemplate mtAccept = MessageTemplate.MatchPerformative(ACLMessage.ACCEPT_PROPOSAL);
            MessageTemplate mtReject = MessageTemplate.MatchPerformative(ACLMessage.REJECT_PROPOSAL);

            ACLMessage mensaje = myAgent.receive(mtAccept);
            if (mensaje == null) mensaje = myAgent.receive(mtReject);

            if (mensaje != null) {
                // se procesa la info del mensaje y actualiza la interfaz.
                String[] contenido = mensaje.getContent().split("-");
                int idSubasta = Integer.parseInt(contenido[0]);
                String tituloLibro = contenido[1];
                float precioLibro = Float.parseFloat(contenido[2]);
                String ganador = contenido[3];

                // se actualizan los datos de la subasta en la interfaz.
                interfaz.actualizarEstadoSubasta(idSubasta, tituloLibro, precioLibro, ganador);
            } else {
                block();
            }
        }
    }

    // sirve para mandar la noti de ganar una subasta
    private class ComportamientoGanarSubasta extends CyclicBehaviour {
        @Override
        public void action() {
            MessageTemplate mt = MessageTemplate.MatchPerformative(ACLMessage.INFORM);
            ACLMessage mensaje = myAgent.receive(mt);

            if (mensaje != null) {
                String[] contenido = mensaje.getContent().split("-");
                int idSubasta = Integer.parseInt(contenido[0]);
                String tituloLibro = contenido[1];
                float precioGanado = Float.parseFloat(contenido[2]);
                String ganador = contenido[3];

                if (myAgent.getLocalName().equals(ganador)) {
                    librosDeseados.remove(tituloLibro); // se elimina el libro de la lista de deseados.
                    interfazComprador.actualizarLista(); // se actualiza la interfaz.
                    System.out.println("[" + getLocalName() + "] ganó la subasta del libro " + tituloLibro);
                }
                interfazComprador.actualizarEstadoEnTabla(idSubasta, tituloLibro, precioGanado, ganador);
            } else {
                block();
            }
        }
    }
}
