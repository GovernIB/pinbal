<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib tagdir="/WEB-INF/tags/pinbal" prefix="pbl"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
<%@ taglib uri="http://www.springframework.org/tags" prefix="spring"%>
<%@ taglib uri="http://www.springframework.org/tags/form" prefix="form"%>
<html>
<head>
	<title><spring:message code="limit.consulta.recobriment.list.titol"/></title>
	<link href="<c:url value="/webjars/datatables/1.10.21/css/dataTables.bootstrap.min.css"/>" rel="stylesheet"/>
	<script src="<c:url value="/webjars/datatables/1.10.21/js/jquery.dataTables.min.js"/>"></script>
	<script src="<c:url value="/webjars/datatables/1.10.21/js/dataTables.bootstrap.min.js"/>"></script>
	<script src="<c:url value="/webjars/datatables-plugins/1.10.20/dataRender/datetime.js"/>"></script>
	<link href="<c:url value="/webjars/select2/4.0.6-rc.1/dist/css/select2.min.css"/>" rel="stylesheet"/>
	<link href="<c:url value="/webjars/select2-bootstrap-theme/0.1.0-beta.10/dist/select2-bootstrap.min.css"/>" rel="stylesheet"/>
	<script src="<c:url value="/webjars/select2/4.0.6-rc.1/dist/js/select2.min.js"/>"></script>
	<script src="<c:url value="/webjars/select2/4.0.6-rc.1/dist/js/i18n/${requestLocale}.js"/>"></script>
<%--	<script src="<c:url value="/js/select2-locales/select2_${requestLocale}.full.min.js"/>"></script>--%>
<%--	<script src="<c:url value="/webjars/jsrender/1.0.0-rc.70/jsrender.min.js"/>"></script>--%>
	<script src="<c:url value="/webjars/mustache.js/3.0.1/mustache.min.js"/>"></script>
	<script src="<c:url value="/js/webutil.common.js"/>"></script>
	<script src="<c:url value="/js/webutil.datatable.js"/>"></script>
	<script src="<c:url value="/js/webutil.modal.js"/>"></script>

	<script>
		$(document).ready(function() {
			$('#table-limits').DataTable({
				autoWidth: false,
				processing: true,
				serverSide: true,
				language: {
					"url": '<c:url value="/js/datatable-language.json"/>'
				},
				ajax: '<c:url value="/limitConRec/datatable"/>',
				order: [[1, 'asc']], // Equivale a data-default-order="1" data-default-dir="asc"
				columns: [
					{ data: 'id', visible: false },
					{ data: 'usuariCodi' },
					{ data: 'descripcio' },
					{ data: 'limitMinutLaboral' },
					{ data: 'limitMinutNoLaboral' },
					{ data: 'limitDiaLaboral' },
					{ data: 'limitDiaNoLaboral' },
					{ data: 'id' }
				],
				columnDefs: [
					{
						targets: [7],
						orderable: false,
						width: "1%",
						render: function (data, type, row, meta) {
							var template = $('#template-accions').html();
							return Mustache.render(template, row);
						}
					}
				]
			});

			$('#table-limits').on('draw.dt', function () {
				$('.confirm-esborrar').click(function() {
					return confirm("<spring:message code="limit.consulta.recobriment.confirmacio.esborrar" javaScriptEscape="true"/>");
				});
			});
		});
	</script>
</head>
<body>
<div class="pull-right">
	<a class="btn btn-primary" href="<c:url value="/limitConRec/new"/>" data-toggle="modal" data-refresh-pagina="true"><i class="fa fa-plus"></i>&nbsp;<spring:message code="limit.consulta.recobriment.nou.limit"/></a>
</div>
<table id="table-limits" data-toggle="datatable" data-url="<c:url value="/limitConRec/datatable"/>"
       class="table table-striped table-bordered">
	<thead>
	<tr>
		<th data-col-name="id" data-visible="false">#</th>
		<th data-col-name="usuariCodi"><spring:message code="limit.consulta.recobriment.grid.usuariCodi"/></th>
		<th data-col-name="descripcio"><spring:message code="limit.consulta.recobriment.grid.descripcio"/></th>
		<th data-col-name="limitMinutLaboral"><spring:message code="limit.consulta.recobriment.grid.limitMinutLaboral"/></th>
		<th data-col-name="limitMinutNoLaboral"><spring:message code="limit.consulta.recobriment.grid.limitMinutNoLaboral"/></th>
		<th data-col-name="limitDiaLaboral"><spring:message code="limit.consulta.recobriment.grid.limitDiaLaboral"/></th>
		<th data-col-name="limitDiaNoLaboral"><spring:message code="limit.consulta.recobriment.grid.limitDiaNoLaboral"/></th>
		<th data-data="id"></th>
	</tr>
	</thead>
</table>
<script id="template-accions" type="x-tmpl-mustache">
	<div class="btn-group">
		<button class="btn btn-primary dropdown-toggle" data-toggle="dropdown"><span class="fa fa-cog"></span>&nbsp;<spring:message code="comu.accions"/>&nbsp;<span class="caret"></span></button>
		<ul class="dropdown-menu dropdown-menu-right">
			<li><a href="limitConRec/{{ id }}" data-toggle="modal"><span class="fas fa-pen"></span>&nbsp;&nbsp;<spring:message code="comu.boto.modificar"/></a></li>
			<li><a href="limitConRec/{{ id }}/delete" class="confirm-esborrar"><span class="fas fa-trash-alt"></span>&nbsp;&nbsp;<spring:message code="comu.boto.esborrar"/></a></li>
		</ul>
	</div>
</script>
</body>
</html>
