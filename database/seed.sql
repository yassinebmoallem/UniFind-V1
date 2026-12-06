 
 
USE unifind_db;
DELETE FROM reports;
ALTER TABLE reports AUTO_INCREMENT = 1;
INSERT INTO reports (type, title, category, description, location, incident_date, reporter_name, contact_email, contact_phone, status) VALUES
('LOST', 'Portefeuille noir', 'Accessoires', 'Portefeuille en cuir noir contenant des cartes. Perdu pendant une séance de révision.', 'Bibliothèque universitaire', '2026-11-28', 'Étudiant démo 1', 'etudiant1@example.com', '+216 20 000 001', 'OPEN'),
('FOUND', 'Portefeuille noir trouvé', 'Accessoires', 'Portefeuille noir en cuir trouvé sur une table près de la bibliothèque.', 'Près de la bibliothèque universitaire', '2026-11-29', 'Étudiant démo 2', 'etudiant2@example.com', NULL, 'OPEN'),
('LOST', 'Clés avec porte-clés bleu', 'Clés', 'Trousseau de trois clés avec un porte-clés bleu en forme de poisson.', 'Bâtiment B, salle B12', '2026-11-25', 'Étudiant démo 3', 'etudiant3@example.com', '+216 20 000 003', 'OPEN'),
('FOUND', 'Trousseau de clés porte-clés bleu', 'Clés', 'Trousseau de clés avec porte-clés bleu retrouvé dans un couloir.', 'Bâtiment B', '2026-11-26', 'Agent démo 1', 'agent1@example.com', NULL, 'OPEN'),
('LOST', 'Ordinateur portable gris', 'Électronique', 'Ordinateur portable gris avec autocollants, rangé dans une housse noire.', 'Amphithéâtre A', '2026-11-30', 'Étudiant démo 4', 'etudiant4@example.com', '+216 20 000 004', 'OPEN'),
('FOUND', 'Ordinateur portable gris trouvé', 'Électronique', 'Ordinateur portable gris avec autocollants oublié sur un siège après le cours.', 'Amphithéâtre A', '2026-12-01', 'Étudiant démo 5', 'etudiant5@example.com', NULL, 'OPEN'),
('LOST', 'Carte d''étudiant', 'Documents', 'Carte d''étudiant perdue lors du déjeuner.', 'Cafétéria', '2026-11-27', 'Étudiant démo 6', 'etudiant6@example.com', NULL, 'MATCHED'),
('FOUND', 'Carte d''étudiant trouvée', 'Documents', 'Carte d''étudiant trouvée sur un plateau à la cafétéria.', 'Cafétéria', '2026-11-27', 'Agent démo 2', 'agent2@example.com', NULL, 'MATCHED'),
('LOST', 'Veste noire', 'Vêtements', 'Veste noire à capuche, taille M, laissée dans les vestiaires.', 'Salle de sport', '2026-11-22', 'Étudiant démo 7', 'etudiant7@example.com', NULL, 'OPEN'),
('FOUND', 'Parapluie rouge', 'Autre', 'Grand parapluie rouge pliant trouvé près de la porte d''entrée.', 'Hall d''entrée', '2026-11-29', 'Agent démo 3', 'agent3@example.com', NULL, 'OPEN'),
('LOST', 'Casque audio blanc', 'Électronique', 'Casque audio sans fil blanc dans un étui gris.', 'Bibliothèque universitaire', '2026-11-30', 'Étudiant démo 8', 'etudiant8@example.com', '+216 20 000 008', 'OPEN'),
('FOUND', 'Casque audio blanc trouvé', 'Électronique', 'Casque audio blanc sans fil trouvé sur un bureau de travail.', 'Bibliothèque, 2e étage', '2026-12-01', 'Agent démo 4', 'agent4@example.com', NULL, 'OPEN'),
('LOST', 'Calculatrice scientifique', 'Livres et fournitures', 'Calculatrice scientifique noire avec le nom gravé au dos.', 'Salle C204', '2026-11-26', 'Étudiant démo 9', 'etudiant9@example.com', NULL, 'OPEN'),
('FOUND', 'Sac à dos bleu marine', 'Sacs', 'Sac à dos bleu marine contenant des cahiers, retrouvé sur le parking.', 'Parking', '2026-11-24', 'Agent démo 5', 'agent5@example.com', NULL, 'RESOLVED'),
('LOST', 'Sac à dos bleu', 'Sacs', 'Sac à dos bleu marine avec des cahiers, oublié près du parking.', 'Parking', '2026-11-23', 'Étudiant démo 10', 'etudiant10@example.com', NULL, 'RESOLVED');
