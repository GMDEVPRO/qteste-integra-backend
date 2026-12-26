# Cadastra o servico gratuito, a agenda semanal e os feriados.
# Uso (na pasta do projeto, com o agendamento-service no ar):
#   powershell -ExecutionPolicy Bypass -File .\scripts\cadastrar-agenda.ps1
param(
    [string]$Api = "http://localhost:8082",
    [string]$Chave = "troque-esta-chave-local"
)

$cabecalhos = @{ "X-Admin-Key" = $Chave }

function Enviar($caminho, $objeto) {
    $json = $objeto | ConvertTo-Json -Compress
    $bytes = [System.Text.Encoding]::UTF8.GetBytes($json)
    Invoke-RestMethod -Method Post -Uri "$Api$caminho" -Headers $cabecalhos -ContentType "application/json; charset=utf-8" -Body $bytes
}

Write-Host "Criando o servico..."
$servico = Enviar "/servicos" @{
    nome           = "Conversa inicial"
    descricao      = "Conversa gratuita de 30 minutos sobre a sua integração de pagamento"
    duracaoMinutos = 30
    preco          = 0
}
Write-Host "Servico criado, id $($servico.id)"

Write-Host "Cadastrando a agenda (segunda a sexta, 09:00-12:00 e 14:00-18:00)..."
$dias = "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY"
$janelas = @(
    @{ ini = "09:00"; fim = "12:00" },
    @{ ini = "14:00"; fim = "18:00" }
)
foreach ($dia in $dias) {
    foreach ($j in $janelas) {
        Enviar "/disponibilidades" @{ servicoId = $servico.id; diaSemana = $dia; horaInicio = $j.ini; horaFim = $j.fim } | Out-Null
    }
}

Write-Host "Bloqueando feriados..."
Enviar "/bloqueios" @{ data = "2026-12-25"; motivo = "Natal" } | Out-Null
Enviar "/bloqueios" @{ data = "2027-01-01"; motivo = "Confraternização Universal" } | Out-Null

Write-Host "Pronto. Confira com: Invoke-RestMethod ""$Api/horarios?servicoId=$($servico.id)&data=AAAA-MM-DD"""
