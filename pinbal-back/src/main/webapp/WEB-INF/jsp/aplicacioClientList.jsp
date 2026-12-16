<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib tagdir="/WEB-INF/tags/pinbal" prefix="pbl"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://www.springframework.org/tags" prefix="spring"%>
<%@ taglib uri="http://www.springframework.org/tags/form" prefix="form"%>
<html>
<head>
	<title><spring:message code="aplicacio.client.list.titol"/></title>
	<link href="<c:url value="/webjars/datatables/1.10.21/css/dataTables.bootstrap.min.css"/>" rel="stylesheet"/>
	<link href="<c:url value="/webjars/select2/4.0.6-rc.1/dist/css/select2.min.css"/>" rel="stylesheet"/>
	<link href="<c:url value="/webjars/select2-bootstrap-theme/0.1.0-beta.10/dist/select2-bootstrap.min.css"/>" rel="stylesheet"/>
	<script src="<c:url value="/webjars/datatables/1.10.21/js/jquery.dataTables.min.js"/>"></script>
	<script src="<c:url value="/webjars/datatables/1.10.21/js/dataTables.bootstrap.min.js"/>"></script>
	<script src="<c:url value="/webjars/select2/4.0.6-rc.1/dist/js/select2.min.js"/>"></script>
	<script src="<c:url value="/webjars/select2/4.0.6-rc.1/dist/js/i18n/${requestLocale}.js"/>"></script>
	<script src="<c:url value="/webjars/momentjs/2.24.0/min/moment.min.js"/>"></script>
	<script src="<c:url value="/js/webutil.datatable.js"/>"></script>
	<script src="<c:url value="/js/webutil.common.js"/>"></script>
	<script src="<c:url value="/js/webutil.modal.js"/>"></script>

	<script>
		$(document).ready(function() {
			var textosApi = {
				<c:forEach var="api" items="${apis}" varStatus="status">
				'${api.valor}': '<spring:message code="${api.textKey}" javaScriptEscape="true"/>'<c:if test="${not status.last}">,</c:if>
				</c:forEach>
			};
			var renderData = function(data) {
				return data == null ? '' : moment(data).format('DD/MM/YYYY HH:mm:ss');
			};
			$('#table-aplicacions-client').DataTable({
				autoWidth: false,
				processing: true,
				serverSide: true,
				language: {
					"url": '<c:url value="/js/datatable-language.json"/>'
				},
				ajax: '<c:url value="/aplicacioClient/datatable"/>',
				order: [[6, 'desc']],
				columns: [
					{ data: 'id', visible: false },
					{ data: 'usuariCodi', render: $.fn.dataTable.render.text() },
					{ data: 'api', render: function(data) { return data == null ? '' : (textosApi[data] || data); } },
					{ data: 'client', render: $.fn.dataTable.render.text() },
					{ data: 'darreraIp', render: $.fn.dataTable.render.text() },
					{ data: 'dataPrimera', render: renderData },
					{ data: 'dataDarrera', render: renderData },
					{ data: 'numPeticions', className: 'text-right' },
					{ data: 'numErrors', className: 'text-right' },
					{ data: 'dataDarrerError', render: renderData }
				]
			});
		});
	</script>
</head>
<body>
	<c:set var="formAction"><c:url value="/aplicacioClient"/></c:set>
	<form:form action="${formAction}" method="post" cssClass="well" modelAttribute="aplicacioClientFiltreCommand">
		<div class="row">
			<div class="col-md-4">
				<pbl:inputText name="text" inline="true" placeholderKey="aplicacio.client.filtre.text"/>
			</div>
			<div class="col-md-3">
				<pbl:inputSelect
					name="api"
					inline="true"
					placeholderKey="aplicacio.client.filtre.api"
					optionItems="${apis}"
					optionValueAttribute="valor"
					optionTextKeyAttribute="textKey"
					emptyOption="true"/>
			</div>
			<div class="col-md-5">
				<div class="pull-right">
					<button id="netejarFiltre" type="submit" name="accio" value="netejar" class="btn btn-default"><spring:message code="comu.boto.netejar"/></button>
					<button id="filtrar" type="submit" name="accio" value="filtrar" class="btn btn-primary"><span class="fa fa-filter"></span> <spring:message code="comu.boto.filtrar"/></button>
				</div>
			</div>
		</div>
	</form:form>

	<p class="text-muted"><spring:message code="aplicacio.client.list.info"/></p>
	<table id="table-aplicacions-client" class="table table-striped table-bordered" style="width: 100%">
		<thead>
		<tr>
			<th>#</th>
			<th><spring:message code="aplicacio.client.grid.usuariCodi"/></th>
			<th><spring:message code="aplicacio.client.grid.api"/></th>
			<th><spring:message code="aplicacio.client.grid.client"/></th>
			<th><spring:message code="aplicacio.client.grid.darreraIp"/></th>
			<th><spring:message code="aplicacio.client.grid.dataPrimera"/></th>
			<th><spring:message code="aplicacio.client.grid.dataDarrera"/></th>
			<th><spring:message code="aplicacio.client.grid.numPeticions"/></th>
			<th><spring:message code="aplicacio.client.grid.numErrors"/></th>
			<th><spring:message code="aplicacio.client.grid.dataDarrerError"/></th>
		</tr>
		</thead>
	</table>
</body>
</html>
