# Forest Glyph — alpha
Glyph Toy pour Nothing Phone (3). Six étapes de croissance, idle discret, lecture locale des notifications Forest officiel (cc.forestapp).
## Installation
Dans Actions > Build Forest Glyph, ouvrir un run réussi et télécharger ForestGlyph-APK. Extraire le ZIP puis installer app-debug.apk. Autoriser les notifications dans Forest Glyph et activer le toy dans les réglages Glyph. Android peut nécessiter « Autoriser les paramètres restreints » pour l'accès aux notifications.
## Limites
Le compte à rebours dépend des notifications de Forest, pas d'une API officielle. Commencer une session après activation de l'accès. Un résultat non confirmé reste inconnu. L'animation est statique en AOD. Aucune permission réseau. APK debug expérimental, matériel non testé.
SDK : https://github.com/Nothing-Developer-Programme/GlyphMatrix-Developer-Kit

## V2
Six stages, stronger canopy animation, rotating arcade coin for at most 60 seconds from completion (elapsed timer is not confirmation of a successful Forest session), then clock. Select Forest Glyph as Always-on Glyph Toy once in Nothing settings. AOD continuous animation is best effort while bound; firmware controls selection, sleep and refresh. Short presses still cycle toys. V1 was signed with an ephemeral debug key; if certificates differ, uninstall V1 before installing V2 and re-enable its permissions. No network permission.
