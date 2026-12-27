/* RELATÓRIO DE SERVIÇOS PRESTADOS — demonstração didática.
   O código abaixo atualiza somente a prévia visível. Não acessa API, não cria
   arquivos e não armazena filtros. PDF, DOCX e XLSX serão gerados no backend. */
(function () {
  'use strict';

  const contracts = {
    horizonte: {code:'CT-2026-012', enterprise:'Unidade Horizonte', services:6, photos:28, locations:3, scope:'Conservação das áreas verdes, manutenção de canteiros e limpeza das áreas de circulação.'},
    ipe: {code:'CT-2026-011', enterprise:'Unidade Ipê', services:9, photos:42, locations:5, scope:'Manutenção paisagística, roçada, poda e conservação dos jardins corporativos.'},
    vale: {code:'CT-2026-010', enterprise:'Unidade Vale', services:4, photos:18, locations:2, scope:'Manutenção dos jardins, controle de espécies invasoras e limpeza das áreas verdes.'}
  };

  const form = document.getElementById('report-form');
  const contractField = document.getElementById('report-contract');
  const startField = document.getElementById('report-start');
  const endField = document.getElementById('report-end');
  const dateError = document.getElementById('date-error');
  const message = document.getElementById('report-message');

  function brazilianDate(value) {
    if (!value) return '';
    const parts = value.split('-');
    return parts[2] + '/' + parts[1] + '/' + parts[0];
  }

  function periodHeading(startValue, endValue) {
    if (!startValue || !endValue) return '';
    const startParts = startValue.split('-');
    const endParts = endValue.split('-');
    if (startParts[0] === endParts[0] && startParts[1] === endParts[1]) {
      const date = new Date(startValue + 'T12:00:00');
      const formatted = new Intl.DateTimeFormat('pt-BR', {month:'long', year:'numeric'}).format(date);
      return formatted.charAt(0).toUpperCase() + formatted.slice(1);
    }
    return brazilianDate(startValue) + ' a ' + brazilianDate(endValue);
  }

  function validatePeriod() {
    const valid = startField.value && endField.value && startField.value <= endField.value;
    dateError.textContent = valid ? '' : 'A data final deve ser igual ou posterior à data inicial.';
    startField.setAttribute('aria-invalid', String(!valid));
    endField.setAttribute('aria-invalid', String(!valid));
    return valid;
  }

  function updatePreview() {
    if (!form.reportValidity() || !validatePeriod()) return false;
    const contract = contracts[contractField.value];
    if (!contract) return false;

    document.getElementById('preview-enterprise').textContent = contract.enterprise;
    document.getElementById('preview-contract').textContent = contract.code;
    document.getElementById('preview-title-text').textContent = document.getElementById('report-title').value;
    document.getElementById('preview-scope').textContent = document.getElementById('report-scope').value || contract.scope;
    document.getElementById('preview-competence').textContent = periodHeading(startField.value, endField.value);
    document.getElementById('preview-period').textContent = brazilianDate(startField.value) + ' a ' + brazilianDate(endField.value);
    document.getElementById('metric-services').textContent = contract.services;
    document.getElementById('metric-photos').textContent = contract.photos;
    document.getElementById('metric-locations').textContent = contract.locations;

    const filters = [
      document.getElementById('filter-activity').value,
      document.getElementById('filter-location').value,
      document.getElementById('filter-worker').value,
      document.getElementById('filter-service-status').value,
      document.getElementById('filter-evidence').value,
      document.getElementById('filter-photo-type').value
    ];
    document.getElementById('preview-filter-summary').innerHTML = '<strong>Filtros aplicados:</strong> ' + filters.join(' · ');
    message.textContent = 'Prévia atualizada para ' + contract.code + ', de ' + brazilianDate(startField.value) + ' a ' + brazilianDate(endField.value) + '.';
    document.getElementById('report-document').scrollIntoView({behavior:'smooth', block:'start'});
    return true;
  }

  document.getElementById('build-report').addEventListener('click', updatePreview);
  contractField.addEventListener('change', function () {
    const contract = contracts[contractField.value];
    if (contract) document.getElementById('report-scope').value = contract.scope;
  });
  startField.addEventListener('change', validatePeriod);
  endField.addEventListener('change', validatePeriod);

  document.querySelectorAll('[data-export]').forEach(function (button) {
    button.addEventListener('click', function () {
      if (!updatePreview()) return;
      const format = button.dataset.export;
      const detail = format === 'XLSX'
        ? 'A planilha conterá abas de resumo, serviços, locais, quantidades e evidências.'
        : 'O documento conterá capa, serviços, fotos, anexos e responsabilidade técnica.';
      message.textContent = format + ' selecionado. ' + detail + ' A geração será conectada ao backend em uma próxima etapa.';
    });
  });
})();
