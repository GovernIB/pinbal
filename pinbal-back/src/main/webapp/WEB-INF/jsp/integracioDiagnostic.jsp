<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib tagdir="/WEB-INF/tags/pinbal" prefix="pbl"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib uri="http://www.springframework.org/tags" prefix="spring"%>

<c:set var="titol"><spring:message code="integracio.diagnostic.titol"/></c:set>
<html>
<head>
	<title>${titol}</title>
	<link href="<c:url value="/webjars/select2/4.0.6-rc.1/dist/css/select2.min.css"/>" rel="stylesheet"/>
	<link href="<c:url value="/webjars/select2-bootstrap-theme/0.1.0-beta.10/dist/select2-bootstrap.min.css"/>" rel="stylesheet"/>
	<script src="<c:url value="/webjars/select2/4.0.6-rc.1/dist/js/select2.min.js"/>"></script>
	<script src="<c:url value="/webjars/select2/4.0.6-rc.1/dist/js/i18n/${requestLocale}.js"/>"></script>
	<script src="<c:url value="/js/webutil.common.js"/>"></script>

	<script>
		$(document).ready(function() {
			diagnostic();
			$('button[name=btnRefrescarDiagnostic]').click(function () {
				diagnostic();
				return false;
			});
		})

		function diagnostic() {
			var integracions = $(".integracio");
			for(var i=0; i<integracions.length; i++) {
				let integracio = integracions.eq(i).data('codi');
				$("#span-refresh-" + integracio).empty().addClass('fa-circle-o-notch');
				$("#span-refresh-" + integracio).addClass('fa-spinner');
				$("#integracio_" + integracio + "_info").empty();
				$("#span-refresh-" + integracio).removeClass("fa-check");
				$("#span-refresh-" + integracio).removeClass("fa-times");
				$("#span-refresh-" + integracio).removeClass("text-success");
				$("#span-refresh-" + integracio).removeClass("text-danger");
				$.ajax({
					method: "GET",
			        url: "<c:url value='/integracio/diagnosticAjax'/>/" + integracio,
			        async: true,
			        success: function(data){
						$("#span-refresh-" + integracio).removeClass('fa-circle-o-notch');
						$("#span-refresh-" + integracio).removeClass('fa-spinner');
						$("#span-refresh-" + integracio).removeClass('fa-retweet');
						if (data.correcte == true) {
							$("#span-refresh-" + integracio).addClass("fa-check text-success");
						    let t = document.createTextNode("    " + data.prova);
							$('#integracio_' + integracio + '_info').append(t);
							debugger;
						}else {
							$("#span-refresh-" + integracio).addClass("fa-times text-danger");
						    let t = document.createTextNode("    "+data.errMsg);
						    $('#integracio_' + integracio + '_info').append(t);
							debugger;
						}
			        }
			    });
			}
		}
	</script>

</head>
<body>

	<ul class="nav nav-tabs" role="tablist">
		<c:forEach var="integracio" items="${integracions}">
			<c:if test="${not empty integracio}">
				<dl class="dl-horizontal">
					<dt class="integracio" id="integracio_${integracio.codi}" data-codi="${integracio.codi}">${integracio.nom}</dt>
					<dd><span id="span-refresh-${integracio.codi}" class="ml-2 fa fa-retweet "></span>
						<p id="integracio_${integracio.codi}_info" style="display:inline;"></p></dd>
				</dl>
			</c:if>
		</c:forEach>
	</ul>
	<div id="modal-botons">
		<button name="btnRefrescarDiagnostic" type="button" id="btnRefrescarDiagnostic" class="btn btn-success"> <span class="fa fa-retweet"></span> <spring:message code="comu.boto.refrescar"/> </button>
		<a href="<c:url value="/integracio"/>" class="btn btn-default" data-modal-cancel="true"><spring:message code="comu.boto.tancar"/></a>
	</div>

</body>
