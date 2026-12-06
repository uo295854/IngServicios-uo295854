from slixmpp import ClientXMPP
import logging      # para el log de depuración
import getpass      # para pedir la contraseña sin que se vea
import os           # para leer la contraseña de una variable de entorno
import ssl          # para el contexto SSL

#class MiBot(ClientXMPP): # Esta es la sintaxis de la herencia en python
class MiBot(ClientXMPP):
    #definición del constructor:
    def __init__(self, jid, clave):
        #llamar al constructor de la clase base
        super().__init__(jid, clave)
        #registrar el callback para el evento "session_start"
        self.add_event_handler("session_start", self.callback_para_session_start)
        #registrar el callback para el evento "message"
        self.add_event_handler("message", self.callback_para_message)
        #ejercicio 8: registrar los callbacks para los eventos de chatstate (XEP-0085)
        self.add_event_handler("chatstate_active", self.callback_chatstate_active)
        self.add_event_handler("chatstate_composing", self.callback_chatstate_composing)
        self.add_event_handler("chatstate_paused", self.callback_chatstate_paused)
        self.add_event_handler("chatstate_inactive", self.callback_chatstate_inactive)
        
    #async definicion del callback para el evento "session_start":
    async def callback_para_session_start(self, evento):
        #enviar stanza de presencia "online"
        print("Sesión iniciada!")
        self.send_presence()
        #enviar stanza de petición del roster
        await self.get_roster()
        print("Roster recibido.")

    #async definicion del callback para el evento "message":
    async def callback_para_message(self, evento):
        recibido = evento['body']
        print(f"Recibido un mensaje de tipo {evento['type']} de {evento['from']}")
        print(f"Que dice: {recibido}")
        
        #si el mensaje es de tipo "chat":
        if evento["type"] == "chat":
            #obtener el origen del mensaje
            origen = evento["from"]
            #obtener el body del mensaje
            body = evento["body"]
            #ejercicio 9: si el mensaje empieza por "=", evaluarlo como expresión
            if body.startswith("="):
                try:
                    # Se evalúa sin builtins ni variables del programa (así no puede
                    # leer, por ejemplo, la variable "clave" con la contraseña del bot)
                    resultado = eval(body[1:], {"__builtins__": {}}, {})
                    respuesta = str(resultado)
                except Exception as e:
                    respuesta = f"Error: {e}"
            else:
                #componer el mensaje "¿%s?" % body
                respuesta = "¿%s?" % body
            #enviar al origen el mensaje que hemos compuesto
            msg = self.Message()        # crear mensaje vacío
            msg["to"] = origen
            msg["type"] = "chat"
            msg["body"] = respuesta
            msg["chat_state"] = "active"    # ejercicio 8: para que Pidgin siga enviando chatstates
            msg.send()                  # sin await: send() no es awaitable

    #ejercicio 8: callbacks para los eventos de chatstate
    async def callback_chatstate_active(self, evento):
        print(f"{evento['from'].bare} está activo")

    async def callback_chatstate_composing(self, evento):
        print(f"{evento['from'].bare} está escribiendo...")

    async def callback_chatstate_paused(self, evento):
        print(f"{evento['from'].bare} ha parado de escribir")

    async def callback_chatstate_inactive(self, evento):
        print(f"{evento['from'].bare} está inactivo")
 
# Programa principal
logging.basicConfig(level=logging.INFO,
                format='%(levelname)-8s %(message)s')


#Pedir al usuario su JID
jid = "bot@ingserv2a"
#Pedir al usuario su contraseña
clave = "1234"
#Pedir al usuario la IP del servidor
ip = input("IP del servidor [localhost]: ") or "localhost"
puerto = 5222
#Instanciar la clase MiBot
#Configurar SSL para que confíe en el certificado del servidor
#Conectar el bot con el servidor
#Arrancar el bucle de eventos

# Instanciar el cliente, con el jid y clave del bot
cliente = MiBot(jid, clave)
# Ejercicio 8: activar la extensión de chatstates
cliente.register_plugin("xep_0085")        # chatstates

# Configurar SSL para que confíe en el certificado del servidor (ver más adelante)
ssl_context = ssl.create_default_context()
# HAY QUE PREPARAR ssl_contex (leer más adelante)
# El certificado se llama como el servidor virtual (la parte del JID tras la @)
servidor = jid.split("@")[1]
cert_file = f"../etc/prosody/certs/{servidor}.crt"
if os.path.exists(cert_file):
    # Opción 2: confiar en el certificado autofirmado del servidor
    print(f"Cargando certificado de confianza desde: {cert_file}")
    ssl_context.load_verify_locations(cert_file)
    # El certificado es para "ingservXX" pero nos conectamos a "localhost"
    ssl_context.check_hostname = False
else:
    # Opción 1: no validar el certificado (solo para pruebas)
    print(f"ADVERTENCIA: no se encontró '{cert_file}'. Se desactiva la validación del certificado.")
    ssl_context.check_hostname = False
    ssl_context.verify_mode = ssl.CERT_NONE
cliente.ssl_context = ssl_context

# Conectar con la IP del servidor. El puerto estándar es el 5222
cliente.connect((ip, puerto))

# Iniciar el bucle de eventos
cliente.process(forever=True)

# El resto es automático. Cuando llegue el momento, nuestros
# callbacks se irán ejecutando