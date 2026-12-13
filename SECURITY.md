# Política de segurança

## Reportar vulnerabilidades
Não publique tokens, senhas, arquivos de sessão, dumps com dados pessoais ou detalhes exploráveis em issues públicas. Para vulnerabilidades, use os canais privados de reporte disponibilizados pelo GitHub em **Security → Advisories**, se habilitados para o repositório.

## Regras de segurança do produto
- O Bridge deve escutar em localhost/rede privada por padrão.
- Não recomendar port-forwarding nem exposição direta à internet.
- Toda rota de comando deve exigir autenticação.
- Validar limites e tipos de todos os comandos recebidos.
- Não executar comandos arbitrários do sistema operacional enviados pelo tablet.
- Logs devem omitir tokens e dados pessoais.
- A versão de desenvolvimento usa HTTP local e token simples; não deve ser tratada como segurança de produção.
