import os
import firebase_admin
from firebase_admin import credentials, messaging

# Cargar credenciales desde el archivo JSON obtenido de Firebase
# (ej. 20) Variable global. Si falla la inicialización se queda en None
# y el servidor Flask sigue arrancando igual.
cred = None
try:
    # (ej. 20) La ruta se compone con __file__ para que no importe desde dónde se lance la app
    json_secrets = os.path.join(os.path.dirname(__file__), "serviceAccount.json")
    cred = credentials.Certificate(json_secrets)
    firebase_admin.initialize_app(cred)
except Exception as e:
    print(f"Error al inicializar Firebase: {e}")
    cred = None


def notificar_amigos(tokens, body):
    # (ej. 20) Si no hay tokens o no hay credenciales, no hace nada
    if not tokens or cred is None:
        print("No se envía la notificación: lista de tokens vacía o sin credenciales")
        return

    notification_title = "Amigos"
    notification_body = body

    try:
        # Inicialización y payload igual que antes
        notification_payload = messaging.Notification(
            title=notification_title,
            body=notification_body
        )

        # El mensaje es de tipo MulticastMessage
        message = messaging.MulticastMessage(
            notification=notification_payload,
            tokens=tokens
        )

        print(f"Enviando mensaje a {len(tokens)} dispositivos...")
        # El envío usa send_each_for_multicast
        response = messaging.send_each_for_multicast(message)
        print(f"Mensaje enviado con éxito: {response.success_count} ok, "
              f"{response.failure_count} fallos")
    except Exception as e:
        print(f"Error al enviar el mensaje: {e}")