import jwt
from datetime import datetime, timedelta, timezone
from pathlib import Path

# Localiza a chave privada utilizada para assinar os tokens
caminho_chave = Path(__file__).parent / "privateKey.pem"
chave_privada = caminho_chave.read_text()

# Gera um token JWT para um usuario
def gerar_token(usuario, perfil, email):

    # Obtem a data e hora atuais
    agora = datetime.now(timezone.utc)

    # Define as informacoes presentes no token
    dados = {
        "iss": "cinema",
        "sub": usuario,
        "upn": usuario,
        "email": email,
        "groups": [perfil],
        "iat": agora,
        "exp": agora + timedelta(hours=1)
    }

    # Assina o token utilizando a chave privada
    return jwt.encode(
        dados, chave_privada, algorithm="RS256"
    )

# Gera o token do administrador
token_admin = gerar_token(
    "administrador", "ADMIN", "admin@cinema.com"
)

# Gera o token do primeiro cliente
token_user = gerar_token(
    "maria", "USER", "maria@email.com"
)

# Gera o token do segundo cliente
token_user2 = gerar_token(
    "joao", "USER", "joao@email.com"
)

# Exibe os tokens gerados
print("TOKEN ADMIN:")
print(token_admin)

print("\nTOKEN USER:")
print(token_user)

print("\nTOKEN USER2:")
print(token_user2)
