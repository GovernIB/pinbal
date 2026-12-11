<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://www.springframework.org/tags" prefix="spring"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
<%@ taglib uri="http://www.springframework.org/tags/form" prefix="form"%>
<%@ taglib tagdir="/WEB-INF/tags/pinbal" prefix="pbl" %>
<html>
<head>
	<title><spring:message code="usuari.codis.form.titol"/></title>
	<link href="<c:url value="/webjars/select2/4.0.6-rc.1/dist/css/select2.min.css"/>" rel="stylesheet"/>
	<link href="<c:url value="/webjars/select2-bootstrap-theme/0.1.0-beta.10/dist/select2-bootstrap.min.css"/>" rel="stylesheet"/>
	<script src="<c:url value="/webjars/select2/4.0.6-rc.1/dist/js/select2.min.js"/>"></script>
	<script src="<c:url value="/webjars/select2/4.0.6-rc.1/dist/js/i18n/${requestLocale}.js"/>"></script>
	<script src="<c:url value="/js/webutil.common.js"/>"></script>
	<script type="application/javascript">
		$(document).ready(function () {
			$('#modificarButton').click(function () {
				processCodis();
			});
		});

		// Format d'una línia: codiAntic=codiNou (s'admeten espais al voltant del '=', però no dins els codis)
		const CODI_REGEX = /^([^\s=]+)\s*=\s*([^\s=]+)$/;

		function escapeHtml(text) {
			return $('<div/>').text(text).html();
		}

		function parseCodis() {
			// Es tenen en compte els salts de línia de Windows (\r\n) i els espais sobrants (copiar i aferrar des d'Excel)
			const canvis = $('#codis').val().split(/\r\n|\r|\n/)
					.map(line => line.trim())
					.filter(line => line !== '')
					.map(line => {
						const match = CODI_REGEX.exec(line);
						return {
							line: line,
							codiAntic: match ? match[1] : null,
							codiNou: match ? match[2] : null,
							error: match ? null : '<spring:message code="usuari.codi.format.error"/>'
						};
					});
			// Detecció de conflictes entre línies: el resultat d'aquests canvis dependria de l'ordre de processament
			const antics = {};
			canvis.forEach(c => { if (c.codiAntic) antics[c.codiAntic] = (antics[c.codiAntic] || 0) + 1; });
			canvis.forEach(c => {
				if (c.error) return;
				if (c.codiAntic === c.codiNou) {
					c.error = '<spring:message code="usuari.codi.igual"/>';
				} else if (antics[c.codiAntic] > 1) {
					c.error = '<spring:message code="usuari.codi.duplicat"/>';
				} else if (antics[c.codiNou]) {
					c.error = '<spring:message code="usuari.codi.encadenat"/>';
				}
			});
			return canvis;
		}

		function processCodis() {
			const processDiv = $('#change-process');
			processDiv.empty();
			const canvis = parseCodis();
			if (canvis.length === 0) {
				return;
			}

			// Si alguna línia és incorrecta, no es processa cap canvi
			if (canvis.some(c => c.error)) {
				processDiv.append('<div class="col-md-12"><div class="alert alert-danger"><spring:message code="usuari.codi.errors.llista"/></div></div>');
				canvis.forEach(c => {
					const lineRow = $('<div class="col-md-12 row mb-2"></div>');
					lineRow.html(
							'<div class="col-md-4 processing-line"><strong>' + escapeHtml(c.line) + '</strong></div>' +
							'<div class="col-md-8 result">' +
							(c.error
									? '<i class="fa fa-times text-danger"></i> <span class="result-info text-danger">' + c.error + '</span>'
									: '<i class="fa fa-check text-muted"></i>') +
							'</div>');
					processDiv.append(lineRow);
				});
				return;
			}

			// Deshabilitar els botons mentre es processa
			toggleButtons(false);
			const opcions = {
				actualitzarHistoric: $('#actualitzarHistoric').is(':checked'),
				actualitzarEstadistiques: $('#actualitzarEstadistiques').is(':checked')
			};

			// Processar línia a línia
			const processNextLine = (index) => {
				if (index >= canvis.length) {
					toggleButtons(true); // Habilitar els botons un cop acabat el processament
					return; // Finalitzar si totes les línies ja s'han processat
				}

				const codiAntic = canvis[index].codiAntic;
				const codiNou = canvis[index].codiNou;
				const lineRow = $('<div class="col-md-12 row mb-2"></div>');
				lineRow.html(
						'<div class="col-md-4 processing-line">' +
						'<span><spring:message code="usuari.codi.processant"/> <strong>' + escapeHtml(codiAntic) + ' -> ' + escapeHtml(codiNou) + '</strong></span> ' +
						'</div>' +
						'<div class="col-md-8 result">' +
						'<i class="fa fa-spinner fa-spin status-icon"></i> ' +
						'</div>' );
				processDiv.append(lineRow);

				// Validar els codis via AJAX
				$.post(urlCanvi(codiAntic, codiNou, 'validateTo'))
						.done(function (response) {
							if (response.usuariActual) {
								// Codi antic és el de l'usuari actual
								lineRow.find('.status-icon').removeClass('fa-spinner fa-spin').addClass('fa-times text-danger');
								lineRow.find('.result').append('<span class="result-info text-danger"><spring:message code="usuari.antic.es.actual"/></span>');
								processNextLine(index + 1);
							} else if (response.codisIguals) {
								lineRow.find('.status-icon').removeClass('fa-spinner fa-spin').addClass('fa-times text-danger');
								lineRow.find('.result').append('<span class="result-info text-danger"><spring:message code="usuari.codi.igual"/></span>');
								processNextLine(index + 1);
							} else if (!response.usuariAnticExists) {
								// Codi antic no existeix
								lineRow.find('.status-icon').removeClass('fa-spinner fa-spin').addClass('fa-times text-danger');
								lineRow.find('.result').append('<span class="result-info text-danger"><spring:message code="usuari.antic.not.found"/></span>');
								processNextLine(index + 1);
							} else {
								lineRow.find('.result').append('<span class="badge">' + response.consultesHistoric + ' <spring:message code="usuari.codi.historic.consultes"/></span> ');
								if (response.usuariNouExists) {
									// Codi nou ja existeix: es demana confirmació per fusionar els usuaris
									confirmAction('usuari.nou.exists', codiAntic, codiNou, function () {
										executeCanviCodi(lineRow, codiAntic, codiNou, opcions, () => processNextLine(index + 1));
									}, function () {
										lineRow.find('.status-icon').removeClass('fa-spinner fa-spin').addClass('fa-times text-danger');
										lineRow.find('.result').append('<span class="result-info text-warning"><spring:message code="usuari.canvi.cancelat"/></span>');
										processNextLine(index + 1);
									});
								} else {
									// Validació correcta, realitzar el canvi
									executeCanviCodi(lineRow, codiAntic, codiNou, opcions, () => processNextLine(index + 1));
								}
							}
						})
						.fail(function () {
							lineRow.find('.status-icon').removeClass('fa-spinner fa-spin').addClass('fa-times text-danger');
							lineRow.find('.result').append('<span class="result-info text-danger"><spring:message code="usuari.codi.validacio.error"/></span>');
							processNextLine(index + 1);
						});
			};

			// Inicia el processament per la primera línia
			processNextLine(0);
		}

		function urlCanvi(codiAntic, codiNou, accio) {
			return '<c:url value="/usuari/usernames/"/>' + encodeURIComponent(codiAntic) + '/' + accio + '/' + encodeURIComponent(codiNou);
		}

		function executeCanviCodi(lineRow, codiAntic, codiNou, opcions, callback) {
			$.post(urlCanvi(codiAntic, codiNou, 'changeTo') + '?' + $.param(opcions))
					.done(function (response) {
						lineRow.find('.status-icon').removeClass('fa-spinner fa-spin').addClass(response.estat === 'OK' ? 'fa-check text-success' : 'fa-times text-danger');
						lineRow.find('.result').append('<span class="badge">Durada: ' + response.duracio + 'ms</span>');

						if (response.estat === 'OK') {
							const notes = [];
							if (!opcions.actualitzarHistoric) notes.push('<spring:message code="usuari.codi.historic.no.actualitzat"/>');
							if (!opcions.actualitzarEstadistiques) notes.push('<spring:message code="usuari.codi.estadistiques.no.actualitzades"/>');
							lineRow.find('.result').append('<span class="result-info text-success">' + response.registresModificats + ' <spring:message code="usuari.codi.processats"/>' +
									(notes.length ? ' (' + notes.join(', ') + ')' : '') + '</span>');
						} else {
							lineRow.find('.result').append('<span class="result-info text-danger">' + escapeHtml(response.errorMessage) + '</span>');
						}
						callback(); // Continuar amb la següent línia
					})
					.fail(function () {
						lineRow.find('.status-icon').removeClass('fa-spinner fa-spin').addClass('fa-times text-danger');
						lineRow.find('.result').append(`<span class="result-info text-danger">Error al processar la línia</span>`);
						callback(); // Continuar amb la següent línia
					});
		}

		function confirmAction(messageCode, codiAntic, codiNou, onContinue, onCancel) {
			const modal = $('<div class="modal" tabindex="-1" role="dialog"></div>');
			modal.html(
					'<div class="modal-dialog" role="document">' +
					'<div class="modal-content">' +
					'<div class="modal-header">' +
					'<h5 class="modal-title"><spring:message code="usuari.nou.exists"/> (' + codiAntic + ' -> ' + codiNou + ')</h5>' +
					'</div>' +
					'<div class="modal-body">' +
					'<p><spring:message code="usuari.nou.exists.detall"/></p>' +
					'</div>' +
					'<div class="modal-footer">' +
					'<button type="button" class="btn btn-primary confirm-continue"><spring:message code="comu.boto.continuar"/></button>' +
					'<button type="button" class="btn btn-secondary confirm-cancel" data-dismiss="modal"><spring:message code="comu.boto.cancelar"/></button>' +
					'</div>' +
					'</div>' +
					'</div>'
			);

			$('body').append(modal);
			modal.modal('show');

			modal.find('.confirm-continue').click(function () {
				modal.modal('hide');
				modal.remove();
				if (onContinue) onContinue();
			});

			modal.find('.confirm-cancel').click(function () {
				modal.modal('hide');
				modal.remove();
				if (onCancel) onCancel();
			});
		}

		function toggleButtons(enable) {
			$('#modificarButton').prop('disabled', !enable);
			$('#modal-botons a').prop('disabled', !enable);
		}

	</script>
	<style>
		hr { margin-top: 20px; margin-bottom: 20px; }
		.processing-line { display: flex; align-items: center; white-space: nowrap; }
		.processing-line .status-icon { margin-left: auto; }
		.result-info { margin-left: 10px; }
	</style>
</head>
<body>
	<form action="#" method="post" class="form-horizontal" role="form" id="codisForm">
		<div class="row">
			<div class="col-md-12">
				<label class="control-label col-xs-2" for="codis">
					<spring:message code="usuari.form.camp.mapeig"/>
				</label>
				<div class="controls col-xs-10">
					<textarea class="form-control" id="codis" rows="6"></textarea>
					<p class="comentari col-xs-12"><spring:message code="usuari.form.camp.mapeig.comentari"/></p>
				</div>
			</div>
		</div>
		<div class="row">
			<div class="col-md-12">
				<div class="controls col-xs-offset-2 col-xs-10">
					<div class="checkbox">
						<label>
							<input type="checkbox" id="actualitzarHistoric" checked="checked"/>
							<spring:message code="usuari.form.camp.historic"/>
						</label>
					</div>
					<p class="comentari"><spring:message code="usuari.form.camp.historic.comentari"/></p>
					<div class="checkbox">
						<label>
							<input type="checkbox" id="actualitzarEstadistiques" checked="checked"/>
							<spring:message code="usuari.form.camp.estadistiques"/>
						</label>
					</div>
					<p class="comentari"><spring:message code="usuari.form.camp.estadistiques.comentari"/></p>
				</div>
			</div>
		</div>
		<hr/>
		<div id="change-process" class="row"></div>
		<div id="modal-botons" class="pull-right">
			<button type="button" class="btn btn-success" id="modificarButton">
				<span class="fa fa-save"></span>
				<spring:message code="comu.boto.modificar"/>
			</button>
			<a href="<c:url value="/"/>" class="btn btn-default" data-modal-cancel="true">
				<span class="fa fa-times"></span>&nbsp;<spring:message code="comu.boto.tancar"/>
			</a>
		</div>
	</form>
</body>
</html>
