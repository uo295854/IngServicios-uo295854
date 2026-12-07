#!/bin/bash
docker run --name amigos_debug \
  -e DEPLOYMENT_MODE=production \
  -e DATABASE_URI=mysql+pymysql://amigosuser:amigospass@basedatos/amigosdb \
  -e PYTHONUNBUFFERED=1 \
  --network pruebas ing_serv_amigos_fcm