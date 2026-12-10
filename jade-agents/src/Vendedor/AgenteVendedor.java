package Vendedor;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.*;
import jade.domain.DFService;
import jade.domain.FIPAException;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;
import java.util.*;

public class AgenteVendedor extends Agent {

    private HashMap<String, Subasta> listaSubastas;
    private InterfazVendedor interfaz; // Interfaz gráfica para el agente vendedor
    private Integer numSubastas = 0; // Contador de subastas creadas

    // Metodo que inicializa el agente
    @Override
    protected void setup() {

        // se crea la lista de subastas
        this.listaSubastas = new HashMap<>();

        // se crea la interfaz gráfica del vendedor
        interfaz = new InterfazVendedor(this);
        interfaz.setTitle(getLocalName());

        // se registra al agente vendedor en las páginas amarillas
        registrarAgente();
    }

    // Metodo para registrar al agente vendedor en las Páginas Amarillas
    private void registrarAgente() {

        DFAgentDescription dfd = new DFAgentDescription();
        dfd.setName(this.getAID());

        ServiceDescription sd = new ServiceDescription();
        sd.setType("book-selling");
        sd.setName("JADE-book-auction");
        dfd.addServices(sd);

        try {
            DFService.register(this, dfd);
            System.out.println("[" + getLocalName() + "] registrado en las páginas amarillas");
        } catch (FIPAException fe) {
            fe.printStackTrace();
        }
    }

    // se llama al finalizar el agente vendedor y se desregistra de las páginas amarillas
    @Override
    protected void takeDown() {
        try {
            DFService.deregister(this);
        } catch (FIPAException fe) {
            fe.printStackTrace();
        }
        System.out.println("Agente vendedor " + getAID().getName() + " terminando.");
    }

    // sirve para añadir un nuevo libro al catálogo
    public Subasta agregarSubasta(String titulo, float precio, int incremento) {

        Subasta subasta = new Subasta(titulo, precio, incremento, 0, numSubastas);

        addBehaviour(new OneShotBehaviour() {
            @Override
            public void action() {
                listaSubastas.put(titulo, subasta);
                System.out.println(titulo + " insertado en el catalogo. Precio = " + precio);

                // se empieza la subasta con un nuevo comportamiento
                addBehaviour(new empezarSubasta(subasta));
            }
        });

        // se actualiza la interfaz gráfica
        interfaz.insertarSubasta(subasta);
        numSubastas += 1;

        return subasta;
    }

    // para gestionar una subasta
    private class empezarSubasta extends Behaviour {

        private ArrayList<AID> compradores;
        private ArrayList<AID> interesados;
        private ArrayList<AID> compradoresParticiparon;
        private MessageTemplate mt;
        private Subasta subasta;
        private Integer iter;
        private Integer cuenta;

        public ArrayList<AID> getInteresados() {
            return interesados;
        }

        public void setIter(int iter) {
            this.iter = iter;
        }

        public empezarSubasta(Subasta subasta) { //inicializa las listas de compradores e interesados y configura la iteracion en 1
            this.compradores = new ArrayList<>();
            this.interesados = new ArrayList<>();
            this.compradoresParticiparon = new ArrayList<>();
            this.iter = 1; //  para que se inicie en iter==1 en action()
            this.cuenta = 0; // flag que indica que no se inició la gestión de las rondas
            this.subasta = subasta;
        }

        @Override
        public void action() {

            if (iter==1) { // se buscan compradores y si no hay no se sale de este paso

                // se buscan los compradores
                buscarCompradores();

                // si hay compradores interesados
                if (!compradores.isEmpty()) {

                    // se les envía un cfp a los compradores
                    ACLMessage cfp = new ACLMessage(ACLMessage.CFP);
                    for (AID c : compradores) {
                        cfp.addReceiver(c); // se añaden receptores para el cfp
                    }
                    // se configura el contenido del mensaje cfp
                    cfp.setContent(this.subasta.getIdSubasta() + "-" + this.subasta.getNombreLibro() + "-" + this.subasta.getPrecioBase() + "-"
                            + this.subasta.getGanadorSubasta());
                    cfp.setConversationId("" + this.subasta.getIdSubasta());
                    cfp.setReplyWith(this.subasta.getIdSubasta() + "" + System.currentTimeMillis());
                    myAgent.send(cfp); // se envía el mensaje

                    // se define la recepción de respuestas
                    mt = MessageTemplate.MatchInReplyTo(cfp.getReplyWith());
                    iter = 2;

                    // si no hay compradores interesados
                    if (cuenta == 0) {
                        myAgent.addBehaviour(new controlRondas(myAgent, 10000, this));
                        cuenta = 1; // Marca que ya se inició el manejo de rondas
                    }

                } else {
                    System.out.println("No hay ningún comprador interesado");
                }

            } else if (iter==2) { // se obtiene la reespuesta de los compradores interesados

                ACLMessage replyCompradores = myAgent.receive(mt);
                if (replyCompradores != null && replyCompradores.getPerformative() == ACLMessage.PROPOSE) {
                    interesados.add(replyCompradores.getSender()); // Añade a la lista de interesados
                    if (!compradoresParticiparon.contains(replyCompradores.getSender())) {
                        compradoresParticiparon.add(replyCompradores.getSender()); // Añade a la lista de participantes
                    }
                    // Actualiza la subasta como "En curso" en la interfaz gráfica
                    interfaz.actualizarEstado(subasta.getIdSubasta(), 2);

                    // Establece el primer interesado como ganador provisional
                    this.subasta.setGanadorSubasta(interesados.get(0).getLocalName());
                    interfaz.actualizarGanador(this.subasta.getIdSubasta(), interesados.get(0).getLocalName());

                    // Envía mensajes a ganadores y perdedores
                    ACLMessage ganador = new ACLMessage(ACLMessage.ACCEPT_PROPOSAL);
                    ACLMessage perdedor = new ACLMessage(ACLMessage.REJECT_PROPOSAL);

                    if (interesados.size() == 1) {
                        // Solo hay un ganador
                        ganador.setContent(this.subasta.getIdSubasta() + "-" + this.subasta.getNombreLibro() + "-" + this.subasta.getPrecioBase() + "-"
                                + this.subasta.getGanadorSubasta());
                        ganador.setConversationId("" + this.subasta.getIdSubasta());
                        ganador.setReplyWith(this.subasta.getIdSubasta() + "" + System.currentTimeMillis());
                        ganador.addReceiver(replyCompradores.getSender());
                        myAgent.send(ganador);
                    } else {
                        // Hay más de un interesado, se envía mensaje de rechazo a perdedores
                        perdedor.setContent(this.subasta.getIdSubasta() + "-" + this.subasta.getNombreLibro() + "-" + this.subasta.getPrecioBase() + "-"
                                + this.subasta.getGanadorSubasta());
                        perdedor.setConversationId("" + this.subasta.getIdSubasta());
                        perdedor.setReplyWith(this.subasta.getIdSubasta() + "" + System.currentTimeMillis());
                        perdedor.addReceiver(replyCompradores.getSender());
                        myAgent.send(perdedor);
                    }
                }

            } else if (iter==3) { // si solo hay un comprador hay que informarle de que ganó y acabar la subasta

                ACLMessage inform = new ACLMessage(ACLMessage.INFORM);
                if (interesados.get(0) != null) {
                    // Mensaje para informar al ganador
                    inform.setContent(this.subasta.getIdSubasta() + "-" + this.subasta.getNombreLibro() + "-" + this.subasta.getPrecioBase() + "-" + interesados.get(0).getLocalName());
                    inform.setConversationId("" + this.subasta.getIdSubasta());

                    // se le envía un inform a todos los que participaron en la subasta diciendole cuánto se pagó y quién ganó
                    for (AID c : compradoresParticiparon) {
                        inform.addReceiver(c); // Envia a todos los participantes
                    }
                    myAgent.send(inform);

                    // Actualiza el estado de la subasta en la interfaz gráfica
                    interfaz.actualizarEstado(subasta.getIdSubasta(), 3);
                    interfaz.actualizarGanador(subasta.getIdSubasta(), interesados.get(0).getLocalName());

                    // Incrementa el número de rondas de la subasta
                    this.subasta.setNumeroRonda(this.subasta.getNumeroRonda() + 1);
                }
                interesados.clear(); // Limpia la lista de interesados
                iter = 0; // Finaliza el comportamiento

            } else if (iter==4) { // se incrementa el precio de la subasta y se inicia una nueva ronda

                this.subasta.setPrecioBase(this.subasta.getPrecioBase() + this.subasta.getIncrementoPrecio()); // Incrementa el precio
                interfaz.actualizarPrecio(this.subasta.getIdSubasta(), this.subasta.getPrecioBase()); // Actualiza en la interfaz
                this.subasta.setNumeroRonda(this.subasta.getNumeroRonda() + 1); // Incrementa el número de ronda
                interesados.clear(); // Limpia la lista de interesados
                iter = 1; // Vuelve al paso 1

            } else if (iter==5) { // en caso de empate

                ACLMessage inform2 = new ACLMessage(ACLMessage.INFORM);
                AID ganador = null;
                if (this.subasta.getGanadorSubasta() != null) {
                    for (AID c : compradores) {
                        if (this.subasta.getGanadorSubasta().equals(c.getLocalName())) {
                            ganador = c;
                        }
                    }

                    // se le envía un inform a todos los que participaron en la subasta diciendole cuánto se pagó y quién ganó
                    for (AID c : compradoresParticiparon) {
                        inform2.addReceiver(c);
                    }
                    float precioEmpate = 0.0f; // Precio en caso de empate
                    inform2.setContent(this.subasta.getIdSubasta() + "-" + this.subasta.getNombreLibro() + "-" + precioEmpate + "-" + ganador.getLocalName());
                    inform2.setConversationId("" + this.subasta.getIdSubasta());
                    myAgent.send(inform2);

                    // Actualiza el estado y precio en la interfaz gráfica
                    interfaz.actualizarEstado(subasta.getIdSubasta(), 3);
                    interfaz.actualizarGanador(subasta.getIdSubasta(), this.subasta.getGanadorSubasta());
                    interfaz.actualizarPrecio(this.subasta.getIdSubasta(), this.subasta.getPrecioBase() - 1.0f);
                }
                interesados.clear(); // Limpia la lista de interesados
                iter = 0; // Finaliza el comportamiento

            }

        }

        // sirve para buscar compradores en las páginas amarillas
        private void buscarCompradores() {
            DFAgentDescription ad = new DFAgentDescription();
            ServiceDescription sd = new ServiceDescription();
            sd.setType("book-buying");
            ad.addServices(sd);

            try {
                // se buscan compradores
                DFAgentDescription[] result = DFService.search(myAgent, ad);
                compradores.clear();

                // se añaden los compradores
                for (DFAgentDescription r : result) {
                    compradores.add(r.getName());
                }
            } catch (FIPAException e) {
                e.printStackTrace();
            }
        }

        @Override
        public boolean done() {
            return iter == 0; // Finaliza cuando el paso es 0
        }
    }

    // "gestiona el tiempo" evaluado periodicamente si hay que seguir buscando compradores, si hay un ganador o si se pasa a una nueva ronda
    private class controlRondas extends TickerBehaviour {

        // Referencia al comportamiento principal de la subasta
        private empezarSubasta comenzarSubasta;

        // Constructor que inicializa el comportamiento, asignando el agente, el tiempo entre ticks y la subasta en curso
        public controlRondas(Agent a, long timeout, empezarSubasta comenzarSubasta) {
            super(a, timeout); // Llama al constructor de la clase padre
            this.comenzarSubasta = comenzarSubasta; // Asocia la subasta a manejar
        }

        @Override
        protected void onTick() {

            // Si no hay ningún comprador interesado
            if (this.comenzarSubasta.getInteresados().isEmpty()) {
                // Si ya hubo al menos una ronda, verifica si puede haber un ganador aunque no haya más interesados
                if (this.comenzarSubasta.subasta.getNumeroRonda() >= 1) {
                    this.comenzarSubasta.setIter(5); // Define el paso para determinar el ganador
                } else {
                    this.comenzarSubasta.setIter(1); // Reinicia el proceso buscando nuevos compradores
                }
            }

            // Si solo hay un comprador interesado, finaliza la subasta y lo declara ganador
            if (this.comenzarSubasta.getInteresados().size() == 1) {
                System.out.println("Solo hay un comprador interesado"); // Mensaje para depuración
                this.comenzarSubasta.setIter(3); // Paso para finalizar subasta
            }

            // Si hay varios compradores interesados, pasa a la siguiente ronda
            if (this.comenzarSubasta.getInteresados().size() > 1) {
                System.out.println("Hay " + this.comenzarSubasta.getInteresados().size() + " compradores interesados");
                this.comenzarSubasta.setIter(4); // Paso para iniciar una nueva ronda
            }
        }
    }
}