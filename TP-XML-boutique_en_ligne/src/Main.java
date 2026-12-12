import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import java.io.InputStream;

public class Main {


    static XPath xpath = XPathFactory.newInstance().newXPath();


    static Document doc;

    public static void main(String[] args) throws Exception {


        System.out.println("PARTIE 1 : VALIDATION XSD");

        boolean valide = valider("boutique.xml");   // doit etre VALIDE
        valider("boutique_invalide.xml");           // doit etre INVALIDE
        System.out.println();

        if (!valide) {
            System.out.println("boutique.xml n'est pas valide : arret du programme.");
            return;
        }


        System.out.println("PARTIE 2 : REQUETES XPATH");
        System.out.println("  Resultat : document VALIDE.");
        System.out.println();


        doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(ouvrir("boutique.xml"));


        liste("1) Tous les noms de produits", "//produit/nom");
        liste("2) Produits en promotion", "//produit[@enPromotion='true']/nom");
        liste("3) Produits en stock", "//produit[@enStock='true']/nom");
        liste("4) Produits a moins de 30 DT", "//produit[prix < 30]/nom");
        liste("5) Produits informatiques",
                "//produit[@categorie='informatique']/nom");
        liste("6) Clients VIP", "//client[@niveauFidelite='VIP']/nom");
        liste("7) Identifiants des commandes payees", "//commande[@statut='payee']/@id");
        liste("8) Produits sans fil", "//produit[tags/tag='sans fil']/nom");

        // --- Requetes qui donnent un NOMBRE ---
        nombre("9) Nombre de produits", "count(//produit)");
        nombre("10) Prix moyen du catalogue", "sum(//produit/prix) div count(//produit)");
        nombre("11) Chiffre d'affaires (commandes payees)", "sum(//commande[@statut='payee']/total)");

        // --- Requete qui donne un TEXTE ---
        texte("12) Nom du client de la commande CMD1",
                "//client[@id=//commande[@id='CMD1']/@clientRef]/nom");
    }


    // Ouvre un fichier place dans le dossier src

    static InputStream ouvrir(String nomFichier) {
        InputStream in = Main.class.getResourceAsStream("/" + nomFichier);
        if (in == null) {
            throw new RuntimeException("Fichier introuvable : " + nomFichier
                    + " (il doit etre dans le dossier src, a cote de Main.java)");
        }
        return in;
    }

    // ---------------------------------------------------------------
    // Verifie un fichier XML avec les regles de boutique.xsd
    // Affiche VALIDE ou INVALIDE (avec la raison) et renvoie true/false
    // ---------------------------------------------------------------
    static boolean valider(String fichierXml) throws Exception {
        SchemaFactory fabrique = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        Schema schema = fabrique.newSchema(new StreamSource(ouvrir("boutique.xsd")));
        try {
            schema.newValidator().validate(new StreamSource(ouvrir(fichierXml)));
            System.out.println("  " + fichierXml + " -> document VALIDE.");
            return true;
        } catch (org.xml.sax.SAXException e) {
            System.out.println("  " + fichierXml + " -> document INVALIDE.");
            System.out.println("    Raison : " + e.getMessage());
            if (e instanceof org.xml.sax.SAXParseException) {
                int ligne = ((org.xml.sax.SAXParseException) e).getLineNumber();
                System.out.println("    Ligne  : " + ligne + " du fichier " + fichierXml);
            }
            return false;
        }
    }


    // Affiche une requete XPath qui renvoie plusieurs resultats

    static void liste(String titre, String requete) throws Exception {
        System.out.println(titre);
        System.out.println("  XPath : " + requete);
        NodeList resultats = (NodeList) xpath.evaluate(requete, doc, XPathConstants.NODESET);
        for (int i = 0; i < resultats.getLength(); i++) {
            Node n = resultats.item(i);
            // getTextContent() donne le texte d'un element ou la valeur d'un attribut
            System.out.println("  - " + n.getTextContent());
        }
        System.out.println();
    }


    // Affiche une requete XPath qui renvoie un nombre (count, sum...)

    static void nombre(String titre, String requete) throws Exception {
        System.out.println(titre);
        System.out.println("  XPath : " + requete);
        Double valeur = (Double) xpath.evaluate(requete, doc, XPathConstants.NUMBER);
        System.out.println("  = " + valeur);
        System.out.println();
    }

    // Affiche une requete XPath qui renvoie un seul texte

    static void texte(String titre, String requete) throws Exception {
        System.out.println(titre);
        System.out.println("  XPath : " + requete);
        String valeur = (String) xpath.evaluate(requete, doc, XPathConstants.STRING);
        System.out.println("  = " + valeur);
        System.out.println();
    }
}



