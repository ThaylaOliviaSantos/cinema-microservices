from pathlib import Path
from cryptography.hazmat.primitives.asymmetric import rsa
from cryptography.hazmat.primitives import serialization

# Identifica a pasta principal do projeto.
pasta = Path(__file__).resolve().parent

# Evita substituir uma chave privada existente.
if (pasta / "privateKey.pem").exists():
    print("Ja existe uma chave privada. Nenhuma chave foi alterada.")
    exit()

# Gera uma chave privada RSA de 2048 bits.
chave_privada = rsa.generate_private_key(
    public_exponent=65537,
    key_size=2048
)

# Obtem a chave publica correspondente.
chave_publica = chave_privada.public_key()

# Converte a chave privada para o formato PEM.
privada_pem = chave_privada.private_bytes(
    encoding=serialization.Encoding.PEM,
    format=serialization.PrivateFormat.PKCS8,
    encryption_algorithm=serialization.NoEncryption()
)

# Converte a chave publica para o formato PEM.
publica_pem = chave_publica.public_bytes(
    encoding=serialization.Encoding.PEM,
    format=serialization.PublicFormat.SubjectPublicKeyInfo
)

# Salva as chaves na pasta principal.
(pasta / "privateKey.pem").write_bytes(privada_pem)
(pasta / "publicKey.pem").write_bytes(publica_pem)

# Copia a chave publica para os dois microservicos.
for servico in ["catalogo-filmes", "sessoes-ingressos"]:
    destino = pasta / servico / "src/main/resources/publicKey.pem"
    destino.write_bytes(publica_pem)

print("Chaves JWT geradas com sucesso!")