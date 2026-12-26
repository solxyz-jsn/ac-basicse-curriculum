$(function () {
  var LIMIT = '2026-12-05';

  function load(customer) {
    $.ajax({
      url: '/api/orders',
      data: { customer: customer },
      dataType: 'json'
    }).done(function (orders) {
      var $rows = $('#rows').empty();
      $.each(orders, function (i, o) {
        $('<tr>')
          .data('no', o.no)
          .toggleClass('late', o.orderedOn < LIMIT)
          .append($('<td>').text(o.no))
          .append($('<td>').text(o.customer))
          .append($('<td>').text(o.orderedOn))
          .append('<td><a href="#" class="hide">隠す</a></td>')
          .appendTo($rows);
      });
      $('#message').text(orders.length + ' 件');
    }).fail(function (xhr) {
      $('#message').text('検索できませんでした(' + xhr.status + ')');
    });
  }

  $('#search').on('submit', function () {
    load($('#customer').val());
    return false;
  });

  $('#rows').on('click', '.hide', function () {
    var $tr = $(this).closest('tr');
    $tr.hide();
    $('#message').text($tr.data('no') + ' を隠しました');
    return false;
  });

  load('');
});
