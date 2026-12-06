#!/bin/bash
docker run --rm -d --name prosody --network pruebas \
  -p 5222:5222 \
  -v $(pwd)/prosody/etc/prosody:/etc/prosody \
  -v $(pwd)/prosody/data:/var/lib/prosody \
  unclev/prosody-docker-extended:0.10