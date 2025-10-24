package com.supernova.orchestrator;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.io.IOException;

public class PomXmlManager {
    private Document document;
    private Element dependenciesElement;

    public PomXmlManager() throws ParserConfigurationException, SAXException, IOException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        File pomFile = new File("pom.xml");
        if (pomFile.exists()) {
            document = builder.parse(pomFile);
            NodeList deps = document.getElementsByTagName("dependencies");
            if (deps.getLength() > 0) {
                dependenciesElement = (Element) deps.item(0);
            } else {
                dependenciesElement = document.createElement("dependencies");
                document.getDocumentElement().appendChild(dependenciesElement);
            }
        } else {
            // Create a basic pom.xml
            document = builder.newDocument();
            Element root = document.createElement("project");
            document.appendChild(root);
            dependenciesElement = document.createElement("dependencies");
            root.appendChild(dependenciesElement);
        }
    }

    public void addDependency(String groupId, String artifactId, String version) {
        Element dependency = document.createElement("dependency");
        addElement(dependency, "groupId", groupId);
        addElement(dependency, "artifactId", artifactId);
        addElement(dependency, "version", version);
        dependenciesElement.appendChild(dependency);
    }

    public void removeDependency(String artifactId) {
        NodeList deps = dependenciesElement.getElementsByTagName("dependency");
        for (int i = 0; i < deps.getLength(); i++) {
            Element dep = (Element) deps.item(i);
            NodeList artifacts = dep.getElementsByTagName("artifactId");
            if (artifacts.getLength() > 0 && artifacts.item(0).getTextContent().equals(artifactId)) {
                dependenciesElement.removeChild(dep);
                break;
            }
        }
    }

    public void save() throws TransformerException {
        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        Transformer transformer = transformerFactory.newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        DOMSource source = new DOMSource(document);
        StreamResult result = new StreamResult(new File("pom.xml"));
        transformer.transform(source, result);
    }

    private void addElement(Element parent, String tag, String text) {
        Element element = document.createElement(tag);
        element.setTextContent(text);
        parent.appendChild(element);
    }
}
