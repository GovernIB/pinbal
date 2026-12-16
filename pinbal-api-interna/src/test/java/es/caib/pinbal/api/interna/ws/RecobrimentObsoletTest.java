package es.caib.pinbal.api.interna.ws;

import es.caib.pinbal.logic.intf.ws.Recobriment;
import org.apache.cxf.Bus;
import org.apache.cxf.BusFactory;
import org.apache.cxf.jaxws.context.WrappedMessageContext;
import org.apache.cxf.jaxws.support.JaxWsServiceFactoryBean;
import org.apache.cxf.message.Exchange;
import org.apache.cxf.message.ExchangeImpl;
import org.apache.cxf.message.Message;
import org.apache.cxf.message.MessageImpl;
import org.apache.cxf.service.Service;
import org.apache.cxf.transport.http.AbstractHTTPDestination;
import org.apache.cxf.wsdl11.ServiceWSDLBuilder;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.wsdl.Definition;
import javax.wsdl.factory.WSDLFactory;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * El servei SOAP de recobriment està obsolet: l'avís es publica al WSDL ({@code wsdl:documentation})
 * i a les capçaleres HTTP de la resposta, sense canviar el contracte (vegeu
 * {@link RecobrimentWsdlContractTest}).
 */
@SuppressWarnings("deprecation")
class RecobrimentObsoletTest {

	private static final String WSDL_NS = "http://schemas.xmlsoap.org/wsdl/";

	@Test
	void elWsdlInclouLAvisDObsolescencia() throws Exception {
		Bus bus = BusFactory.newInstance().createBus();
		try {
			JaxWsServiceFactoryBean factory = new JaxWsServiceFactoryBean();
			factory.setBus(bus);
			factory.setServiceClass(Recobriment.class);
			Service service = factory.create();
			Definition definition = new ServiceWSDLBuilder(bus, service.getServiceInfos()).build();
			StringWriter writer = new StringWriter();
			WSDLFactory.newInstance().newWSDLWriter().writeWSDL(definition, writer);
			DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
			dbf.setNamespaceAware(true);
			Document wsdl = dbf.newDocumentBuilder().parse(
					new ByteArrayInputStream(writer.toString().getBytes(StandardCharsets.UTF_8)));

			Element arrel = wsdl.getDocumentElement();
			assertEquals(Recobriment.AVIS_OBSOLET, documentacio(arrel), writer.toString());
			Element portType = (Element) arrel.getElementsByTagNameNS(WSDL_NS, "portType").item(0);
			assertEquals(Recobriment.AVIS_OBSOLET, documentacio(portType), writer.toString());
		} finally {
			bus.shutdown(true);
		}
	}

	@Test
	void afegeixLesCapcaleresHttpDObsolescenciaALaResposta() {
		// Missatge d'entrada tal com el deixa el transport servlet de CXF (JBossWS i Spring Boot)
		Exchange exchange = new ExchangeImpl();
		Message in = new MessageImpl();
		in.setExchange(exchange);
		exchange.setInMessage(in);
		HttpServletRequest request = mock(HttpServletRequest.class);
		when(request.getContextPath()).thenReturn("/pinbalapi/interna");
		HttpServletResponse response = mock(HttpServletResponse.class);
		in.put(AbstractHTTPDestination.HTTP_REQUEST, request);
		in.put(AbstractHTTPDestination.HTTP_RESPONSE, response);

		RecobrimentBean.afegirCapcaleresObsolet(new WrappedMessageContext(in));

		verify(response).setHeader("Deprecation", RecobrimentBean.HEADER_DEPRECATION);
		verify(response).setHeader("Warning", RecobrimentBean.HEADER_WARNING);
		verify(response).addHeader("Link", "</pinbalapi/interna/recobriment/v2>; rel=\"successor-version\"");
		assertTrue(RecobrimentBean.HEADER_WARNING.startsWith("299 - \""));
		// Les capçaleres HTTP han de ser ASCII
		assertTrue(StandardCharsets.US_ASCII.newEncoder().canEncode(RecobrimentBean.HEADER_WARNING));
	}

	@Test
	void senseRespostaServletNoFaRes() {
		Exchange exchange = new ExchangeImpl();
		Message in = new MessageImpl();
		in.setExchange(exchange);
		exchange.setInMessage(in);
		RecobrimentBean.afegirCapcaleresObsolet(new WrappedMessageContext(in));
	}

	private static String documentacio(Element element) {
		NodeList fills = element.getChildNodes();
		for (int i = 0; i < fills.getLength(); i++) {
			if (fills.item(i) instanceof Element
					&& "documentation".equals(fills.item(i).getLocalName())
					&& WSDL_NS.equals(fills.item(i).getNamespaceURI())) {
				return fills.item(i).getTextContent();
			}
		}
		return null;
	}

}
