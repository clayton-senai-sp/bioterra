/* Exceção solicitada: jQuery/DataTables apenas para apresentação da tabela.
   Sem Ajax, stateSave, armazenamento, simulação de CRUD ou regra de negócio. */
$(function () {
  // O $ vem do jQuery. Este bloco espera o HTML ficar pronto antes de procurar a tabela.
  // O ponto indica uma classe CSS: todas as tabelas com js-datatable recebem o plugin.
  $('.js-datatable').each(function () {
    const tabela = $(this);
    const rotulos = tabela.find('thead th').map(function () {
      return $(this).text().trim();
    }).get();

    // No celular cada linha vira um cartão. O rótulo mantém o significado de cada célula.
    tabela.find('tbody tr').each(function () {
      $(this).children('td').each(function (indice) {
        $(this).attr('data-label', rotulos[indice] || 'Informação');
      });
    });
    tabela.addClass('mobile-table-ready');
    tabela.closest('.table-wrap').addClass('mobile-card-wrap');

    tabela.DataTable({
    // Índices começam em zero. A coluna 0 é o ID e desc significa decrescente.
    order: [[0, 'desc']], pageLength: window.matchMedia('(max-width: 767px)').matches ? 5 : 10,
    lengthMenu: [5, 10, 25, 50],
    // Não gravar preferências no navegador. A largura é controlada pelo CSS.
    stateSave: false, autoWidth: false,
    // -1 é a última coluna (Ações). Botões não precisam de ordenação nem busca.
    columnDefs: [{targets: -1, orderable: false, searchable: false}],
    // Tradução local: os marcadores _TOTAL_, _START_ etc. são trocados pelo plugin.
    language: {
      emptyTable: 'Nenhum registro disponível', info: 'Mostrando _START_ a _END_ de _TOTAL_ registros',
      infoEmpty: 'Nenhum registro para mostrar', infoFiltered: '(filtrados de _MAX_ registros)',
      lengthMenu: 'Mostrar _MENU_ registros', loadingRecords: 'Carregando...', processing: 'Processando...',
      search: 'Buscar nesta lista:', searchPlaceholder: 'Nome, número ou situação', zeroRecords: 'Nenhum registro encontrado',
      paginate: {first: '<<', last: '>>', next: '>', previous: '<'},
      aria: {orderable: 'Ordenar por esta coluna', orderableReverse: 'Inverter a ordenação', orderableRemove: 'Remover ordenação',
        paginate: {first:'Primeira', last:'Última', next:'Próxima', previous:'Anterior', number:'Página '}},
      thousands: '.', decimal: ','
    }
    });
  });
});
