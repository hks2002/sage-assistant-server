# Changelog

## [5.2.0](https://github.com/hks2002/sage-assistant-server/compare/v5.1.0...v5.2.0) (2026-12-31)


### Features

* ✨more field for stock history ([b5a5b0e](https://github.com/hks2002/sage-assistant-server/commit/b5a5b0ec4c06fd63fdf00c9e028ffd1feee75a1f))
* ✨request with token ([90730c9](https://github.com/hks2002/sage-assistant-server/commit/90730c9486c77133123effb9163697f9c7a8c6ae))


### Bug Fixes

* 🐛 fix stock history sql bug ([5ffe8b8](https://github.com/hks2002/sage-assistant-server/commit/5ffe8b8deecff6289c0797047a91d1f24821f7cb))
* 🐛support for token request ([aaa6377](https://github.com/hks2002/sage-assistant-server/commit/aaa63777a046b2bb0e98d2afc88e9de3d71b5b7b))

## [5.1.0](https://github.com/hks2002/sage-assistant-server/compare/v5.0.0...v5.1.0) (2026-12-30)


### Features

* ✨ sql statement missing checking ([f0980e7](https://github.com/hks2002/sage-assistant-server/commit/f0980e7391545112a2aa11f950067b25b638aa7c))
* ✨add accountant and developer in commonMapper ([72addb9](https://github.com/hks2002/sage-assistant-server/commit/72addb9d5504731dcd13cb2614035aa35de2cc3c))
* ✨add Finance batch ([ec159fd](https://github.com/hks2002/sage-assistant-server/commit/ec159fdbc6b4a5be1300e841538e38051561241c))
* ✨add Finance mapper and handler ([ea03ec5](https://github.com/hks2002/sage-assistant-server/commit/ea03ec53e4692dd493d47a502bb1e851067de836))
* ✨add language english to Mssql server ([25fc8bb](https://github.com/hks2002/sage-assistant-server/commit/25fc8bb4b72523814cd8adbc2c114557d3b77c71))
* ✨add PN search mode ([75f6b51](https://github.com/hks2002/sage-assistant-server/commit/75f6b51d52cd3286cedf0b0f81c8b21da4464fcd))
* ✨add router for finance and sage dev ([4dff768](https://github.com/hks2002/sage-assistant-server/commit/4dff76823cffc3f4a5967743c7020ec5a2c8b664))
* ✨add row number and pagination for sage dev query ([a3b8803](https://github.com/hks2002/sage-assistant-server/commit/a3b880343bf4c27b1080e5b132a2f6c067e05002))
* ✨add SageDev Mapper and Handler ([46799de](https://github.com/hks2002/sage-assistant-server/commit/46799defe2994abc3dcb473db40514e9f4e6ecaf))
* ✨batch account entry ([2c392ef](https://github.com/hks2002/sage-assistant-server/commit/2c392efb2e73ccee394492f1c46813ef484ce1e7))
* ✨request guard support ([6c30078](https://github.com/hks2002/sage-assistant-server/commit/6c300781feca15b67c4e7ac2c9c920cb2b157ffd))
* ✨support second batch tool sheet name ([2075f39](https://github.com/hks2002/sage-assistant-server/commit/2075f392d001a9b45861e2593110dc41f37da563))
* ✨token request support ([9ab4b1a](https://github.com/hks2002/sage-assistant-server/commit/9ab4b1a2aefb6adf3b8184a8cddc218b138d0a1b))
* ✨update router ([f371636](https://github.com/hks2002/sage-assistant-server/commit/f3716368c221a6d56319b661d1d7c389b81935e2))
* ✨upload xml mapper to db ([ad630c5](https://github.com/hks2002/sage-assistant-server/commit/ad630c51e9668e00ef8a2c9d8d834ef3445eb460))


### Bug Fixes

* 🐛 fix limit 100 record result ([85ccb15](https://github.com/hks2002/sage-assistant-server/commit/85ccb15e26b0106bbf862e9eefa4244472fa5c7a))
* 🐛fix commonMapper error ([66e7685](https://github.com/hks2002/sage-assistant-server/commit/66e7685328ffa13a57e01ce496db1c01f4e26206))
* 🐛fix empty common data code value ([c953b67](https://github.com/hks2002/sage-assistant-server/commit/c953b67a8ca3c0c1dccdb9e6ca41c1a8bd56f2d5))
* 🐛fix FinanceMapper ([3935cfa](https://github.com/hks2002/sage-assistant-server/commit/3935cfa8047847e999e105ceff051f8febaee92f))
* 🐛fix request url bug ([cab0187](https://github.com/hks2002/sage-assistant-server/commit/cab01874a85686f62adf0666780d5be72dea844e))
* 🐛new Account entry field ([9436a77](https://github.com/hks2002/sage-assistant-server/commit/9436a776b4ef34bfe495e18164269220dcbcdb3f))


### Performance Improvements

* 🚀improve common data batch query ([31dbc8d](https://github.com/hks2002/sage-assistant-server/commit/31dbc8da9d14d3774ad45cefd763ddaaeec3d8f1))

## [5.0.0](https://github.com/hks2002/sage-assistant-server/compare/v4.1.0...v5.0.0) (2026-12-20)


### ⚠ BREAKING CHANGES

* ♻️Vertx Coming

### Code Refactoring

* ♻️Vertx Coming ([126e8ba](https://github.com/hks2002/sage-assistant-server/commit/126e8bab514a3a3990462fa32e8e7e8207cfc2be))

## [6.0.0](https://github.com/hks2002/sage-assistant-server/compare/v5.0.0...v6.0.0) (2026-12-19)


### ⚠ BREAKING CHANGES

* ♻️Vertx Coming
* 📦new project

### Features

* ✨ add quote for sales ([06ec600](https://github.com/hks2002/sage-assistant-server/commit/06ec600ea8714b9c4de150ebf459e335446d6811))
* ✨add %% search for customer supplier ([af865e0](https://github.com/hks2002/sage-assistant-server/commit/af865e023b222c5d389df6b4f81e019720cf4051))
* ✨add attachment for China server ([36da5b8](https://github.com/hks2002/sage-assistant-server/commit/36da5b89b3970d7963bd94ac20439fadf97eb465))
* ✨add auth filter ([e27e72e](https://github.com/hks2002/sage-assistant-server/commit/e27e72e2f86ebe9ea0c2e3169735df7561b32e75))
* ✨add duplicated PO function ([fc5522d](https://github.com/hks2002/sage-assistant-server/commit/fc5522de14680a152202efd62da1169e2c1eeff0))
* ✨add duplicated PO function ([4628872](https://github.com/hks2002/sage-assistant-server/commit/4628872533218e954b37c797560641c65fb4f3a3))
* ✨add duplicated PO RA fun ([5d388b5](https://github.com/hks2002/sage-assistant-server/commit/5d388b5d353837c926aee15f609f634bb9ceb56a))
* ✨add link items ([2ced9d3](https://github.com/hks2002/sage-assistant-server/commit/2ced9d36613fe437d5de86f3662f63be935e6829))
* ✨add pn cost for purchase pn ([ed0c045](https://github.com/hks2002/sage-assistant-server/commit/ed0c045724324917c417eb5ca47eef598794d1a8))
* ✨add projectNO filter for tracking ([0930212](https://github.com/hks2002/sage-assistant-server/commit/093021225406ea88a247575598091f1b421b7410))
* ✨add QC notice ([e16b035](https://github.com/hks2002/sage-assistant-server/commit/e16b03520400e3f172a11b29ca73b6c74ccdc764))
* ✨add top PN summary ([c7a59e8](https://github.com/hks2002/sage-assistant-server/commit/c7a59e80f9c08602c407007c318ec96789561fc3))
* ✨add user log docs ([82d3943](https://github.com/hks2002/sage-assistant-server/commit/82d39436d9412fbfdaa32002176d521225974d22))
* ✨attachment result cache ([a7bdf0d](https://github.com/hks2002/sage-assistant-server/commit/a7bdf0d36ee1700eae2ad0406c45a48c7bbfa808))
* ✨attachment result cache ([505ca31](https://github.com/hks2002/sage-assistant-server/commit/505ca3105623875e74181bd1f40bbba5e8642274))
* ✨improve login performance ([8636835](https://github.com/hks2002/sage-assistant-server/commit/8636835931d95ce2c7589cfdbe5ad8075894f916))
* ✨improve shadow PN history ([cde79d3](https://github.com/hks2002/sage-assistant-server/commit/cde79d3d2d83e70a20cd122f4340d46b31cbca5f))
* ✨keep json field seq same with POJO def ([41f2e3c](https://github.com/hks2002/sage-assistant-server/commit/41f2e3c3885a0d47ec4d4e76e0ec6fc76e0363d6))
* ✨mass update ([cdb286b](https://github.com/hks2002/sage-assistant-server/commit/cdb286b80ad09113c57a685ac1912dd5dd229d13))
* ✨multi database support ([d9f2f76](https://github.com/hks2002/sage-assistant-server/commit/d9f2f76102be72be51d790737de04f4d197a32c8))
* ✨new project cost ([ce72bdb](https://github.com/hks2002/sage-assistant-server/commit/ce72bdb062118ebe76e8e59c42462d9e6cd5bdde))
* ✨notice for SGP by teams ([004fb66](https://github.com/hks2002/sage-assistant-server/commit/004fb6634b5d7b612a5c3490e590005bd44afdd5))
* ✨PNOGSEM Inventory Info ([2a82065](https://github.com/hks2002/sage-assistant-server/commit/2a82065c7dcb983edaa203902dea02e9216f51ed))
* ✨send webhook with limit freq ([c9c5a13](https://github.com/hks2002/sage-assistant-server/commit/c9c5a13b5c5d549026e17ea5dc5365d386940fd8))
* ✨update sage report print ([cbf0c79](https://github.com/hks2002/sage-assistant-server/commit/cbf0c79d1336932d6d1a928fbb8988d283bfb8d1))
* ✨update sales order data ([4043c5d](https://github.com/hks2002/sage-assistant-server/commit/4043c5d1b1142cdceb477326f274388821e37038))
* ✨update supplier data ([91c1689](https://github.com/hks2002/sage-assistant-server/commit/91c1689c21df3833c46a330e208e637b0187556e))
* ✨update suspect Duplicate ([c24b1d1](https://github.com/hks2002/sage-assistant-server/commit/c24b1d1ac69c5b441e485c9037e7abf94936a7c0))
* ✨we chart message ([9372bde](https://github.com/hks2002/sage-assistant-server/commit/9372bdec0541c623a001b8c2df77f4d5f5aa1e51))
* ✨we work message ([bb9e293](https://github.com/hks2002/sage-assistant-server/commit/bb9e29366fcc62377a8cea6a3ef7b2e60cbbf08f))
* ✨webdav support ([77967aa](https://github.com/hks2002/sage-assistant-server/commit/77967aaa656e71e612eaf3ef2b6ec9c27242eb64))
* add h2 db support ([6f99fe5](https://github.com/hks2002/sage-assistant-server/commit/6f99fe5517fb1f0dabc276018cbf4dde5ae1631d))
* add order type fileter ([a948779](https://github.com/hks2002/sage-assistant-server/commit/a948779f35330144c507bb639c639338e314cc03))
* add status tracking ([4f7ac93](https://github.com/hks2002/sage-assistant-server/commit/4f7ac936307b5f460dbb08185e8d1477b0686abb))
* change currency from web to sage ([d0858ee](https://github.com/hks2002/sage-assistant-server/commit/d0858ee1ac6b08f705ac493566439dffdff6b5e6))
* change for new web project ([3e5f634](https://github.com/hks2002/sage-assistant-server/commit/3e5f6342296a8cd27c845160bdbb83d62ac3901d))
* common update ([21cc42c](https://github.com/hks2002/sage-assistant-server/commit/21cc42ca6def4a71d2d5c390721a615a9e185394))
* update fastjson to 1.2.83 ([735914b](https://github.com/hks2002/sage-assistant-server/commit/735914b2395ea011d827d5686edcd706fdcb78ba))
* use data from sage for tracking ([5f413cb](https://github.com/hks2002/sage-assistant-server/commit/5f413cb42131877b1d6078754abd0b67d5da877a))


### Bug Fixes

* 🐛change attachment for new product files ([3c05038](https://github.com/hks2002/sage-assistant-server/commit/3c05038226b8abc686d6c380961304aceb767b48))
* 🐛china ip range changed ([4173bb6](https://github.com/hks2002/sage-assistant-server/commit/4173bb6e6c90b9c12b6cdb18df9be2b57d9590e4))
* 🐛DateTo add 23:59:59 ([e7709e3](https://github.com/hks2002/sage-assistant-server/commit/e7709e3f21bcfb0c629801324e2de35aa9e157e0))
* 🐛field name ([bd387b8](https://github.com/hks2002/sage-assistant-server/commit/bd387b8fd1a345fe989dd2fc0f8d26325066ba3e))
* 🐛fix analyses bugs ([4b6b8fe](https://github.com/hks2002/sage-assistant-server/commit/4b6b8febd8989a46fe2d052055eb40edf8171a7c))
* 🐛fix analyses sql error ([e4937dc](https://github.com/hks2002/sage-assistant-server/commit/e4937dcf73ef10d72d912128d0f3a70f1cb29e7e))
* 🐛fix cost bugs ([3528613](https://github.com/hks2002/sage-assistant-server/commit/3528613a811a3a66cc002f4bc4814b5359a0cc6a))
* 🐛fix duplicated po ([a14f56d](https://github.com/hks2002/sage-assistant-server/commit/a14f56dd883297c408983662100b42e5323271f3))
* 🐛fix duplicated po ([ed402bd](https://github.com/hks2002/sage-assistant-server/commit/ed402bd79d77e3aa1ef0d6abe72ca86c7650d38f))
* 🐛fix duplicated po ([e2b3f70](https://github.com/hks2002/sage-assistant-server/commit/e2b3f70c84d576227b2703b2290344a7a8af2866))
* 🐛fix empty ori project no link in purchase ([ea2db6e](https://github.com/hks2002/sage-assistant-server/commit/ea2db6e823cca9eae2415730107b631bdee8959c))
* 🐛fix invoice pay ([f2e6a6c](https://github.com/hks2002/sage-assistant-server/commit/f2e6a6c02a93f31916eda82947aafc26e0f93ebe))
* 🐛fix invoice pay mapper error ([e7a5b90](https://github.com/hks2002/sage-assistant-server/commit/e7a5b902792b133571d244dc4586cb64b9a6c56e))
* 🐛fix invoice pay sql bugs ([638ceae](https://github.com/hks2002/sage-assistant-server/commit/638ceaecfcd83037a62c7e4352687ffaefafa66d))
* 🐛fix open sales items bug ([297b678](https://github.com/hks2002/sage-assistant-server/commit/297b678ac9bfdcf5be5556051d9d30c7c81cc124))
* 🐛fix pn cost sql text error ([fade4d1](https://github.com/hks2002/sage-assistant-server/commit/fade4d136b4924ae1bb8cf16ae0a7854ec8d74d9))
* 🐛fix sql bug ([20682dd](https://github.com/hks2002/sage-assistant-server/commit/20682dd55d15ca29954e7d5d54d55622019924c2))
* 🐛fix srvdata url link ([91ea9ea](https://github.com/hks2002/sage-assistant-server/commit/91ea9ea611e4c194d0bd064dca031628e12d5e07))
* 🐛fix string converter quotation bug ([a92f711](https://github.com/hks2002/sage-assistant-server/commit/a92f711e124b538e9df8397b5320c13a89bd002c))
* 🐛fix upload file bugs ([597b036](https://github.com/hks2002/sage-assistant-server/commit/597b0364f5bff4c3494d97d722bdbcac29fbe38d))
* 🐛fix version error ([ba99c4a](https://github.com/hks2002/sage-assistant-server/commit/ba99c4aad4db6d8e4c7c9d60461e21baa40a49fb))
* 🐛pn end with _- ([fff06be](https://github.com/hks2002/sage-assistant-server/commit/fff06beacf9f906684deb0d29b522eecee16c7c9))
* 🐛project ori field sql empty error ([4266107](https://github.com/hks2002/sage-assistant-server/commit/4266107680938605cce94696d190faa022cef776))
* 🐛rename dir dirty data function name ([96c75c6](https://github.com/hks2002/sage-assistant-server/commit/96c75c6a6fafdc2290e0cbea88ffe6461a010778))
* 🐛setScale rounding ([ae6c8a8](https://github.com/hks2002/sage-assistant-server/commit/ae6c8a8f1f44ef1cc1aa5583d494f170f41f8db8))
* 🐛to solve tiff files problem ([dc23f9f](https://github.com/hks2002/sage-assistant-server/commit/dc23f9fd26f50098983921a902ddb0c265491b37))


### Performance Improvements

* 🚀rewrite sql for suspect duplicate ([e522ee1](https://github.com/hks2002/sage-assistant-server/commit/e522ee13f825d05f253e076808c25e3c1ed3ffdc))


### Documentation

* 📚update readme ([7ae4878](https://github.com/hks2002/sage-assistant-server/commit/7ae4878f1abc8261bb18e64de73239eda9f9eea0))


### Code Refactoring

* ♻️Vertx Coming ([f937c58](https://github.com/hks2002/sage-assistant-server/commit/f937c588697159e743c91e45d8aa21d3517befb2))
* 📦new project ([57fed8f](https://github.com/hks2002/sage-assistant-server/commit/57fed8f087f0686ee9e6d1d7a70108a0c1ce595f))

## [5.0.0](https://github.com/hks2002/sage-assistant-server/compare/v4.1.0...v5.0.0) (2026-12-19)


### ⚠ BREAKING CHANGES

* ♻️Vertx Coming

### Code Refactoring

* ♻️Vertx Coming ([f937c58](https://github.com/hks2002/sage-assistant-server/commit/f937c588697159e743c91e45d8aa21d3517befb2))

## [5.0.0](https://github.com/hks2002/sage-assistant-server/compare/v4.1.0...v5.0.0) (2026-09-04)


### ⚠ BREAKING CHANGES

* ♻️Change to Vertx

### Code Refactoring

* ♻️Change to Vertx ([9f069c5](https://github.com/hks2002/sage-assistant-server/commit/9f069c5f2eb651e2f88a012777af2247e322dd48))

## [4.1.0](https://github.com/hks2002/sage-assistant-server/compare/v4.0.0...v4.1.0) (2026-09-03)


### Features

* ✨ add quote for sales ([06ec600](https://github.com/hks2002/sage-assistant-server/commit/06ec600ea8714b9c4de150ebf459e335446d6811))
* ✨add auth filter ([e27e72e](https://github.com/hks2002/sage-assistant-server/commit/e27e72e2f86ebe9ea0c2e3169735df7561b32e75))
* ✨add QC notice ([e16b035](https://github.com/hks2002/sage-assistant-server/commit/e16b03520400e3f172a11b29ca73b6c74ccdc764))
* ✨add top PN summary ([c7a59e8](https://github.com/hks2002/sage-assistant-server/commit/c7a59e80f9c08602c407007c318ec96789561fc3))
* ✨add user log docs ([82d3943](https://github.com/hks2002/sage-assistant-server/commit/82d39436d9412fbfdaa32002176d521225974d22))
* ✨improve login performance ([8636835](https://github.com/hks2002/sage-assistant-server/commit/8636835931d95ce2c7589cfdbe5ad8075894f916))
* ✨improve shadow PN history ([cde79d3](https://github.com/hks2002/sage-assistant-server/commit/cde79d3d2d83e70a20cd122f4340d46b31cbca5f))
* ✨keep json field seq same with POJO def ([41f2e3c](https://github.com/hks2002/sage-assistant-server/commit/41f2e3c3885a0d47ec4d4e76e0ec6fc76e0363d6))
* ✨mass update ([cdb286b](https://github.com/hks2002/sage-assistant-server/commit/cdb286b80ad09113c57a685ac1912dd5dd229d13))
* ✨multi database support ([d9f2f76](https://github.com/hks2002/sage-assistant-server/commit/d9f2f76102be72be51d790737de04f4d197a32c8))
* ✨new project cost ([ce72bdb](https://github.com/hks2002/sage-assistant-server/commit/ce72bdb062118ebe76e8e59c42462d9e6cd5bdde))
* ✨notice for SGP by teams ([004fb66](https://github.com/hks2002/sage-assistant-server/commit/004fb6634b5d7b612a5c3490e590005bd44afdd5))
* ✨PNOGSEM Inventory Info ([2a82065](https://github.com/hks2002/sage-assistant-server/commit/2a82065c7dcb983edaa203902dea02e9216f51ed))
* ✨send webhook with limit freq ([c9c5a13](https://github.com/hks2002/sage-assistant-server/commit/c9c5a13b5c5d549026e17ea5dc5365d386940fd8))
* ✨update sage report print ([cbf0c79](https://github.com/hks2002/sage-assistant-server/commit/cbf0c79d1336932d6d1a928fbb8988d283bfb8d1))
* ✨update sales order data ([4043c5d](https://github.com/hks2002/sage-assistant-server/commit/4043c5d1b1142cdceb477326f274388821e37038))
* ✨update supplier data ([91c1689](https://github.com/hks2002/sage-assistant-server/commit/91c1689c21df3833c46a330e208e637b0187556e))
* ✨update suspect Duplicate ([c24b1d1](https://github.com/hks2002/sage-assistant-server/commit/c24b1d1ac69c5b441e485c9037e7abf94936a7c0))
* ✨we chart message ([9372bde](https://github.com/hks2002/sage-assistant-server/commit/9372bdec0541c623a001b8c2df77f4d5f5aa1e51))
* ✨we work message ([bb9e293](https://github.com/hks2002/sage-assistant-server/commit/bb9e29366fcc62377a8cea6a3ef7b2e60cbbf08f))
* ✨webdav support ([77967aa](https://github.com/hks2002/sage-assistant-server/commit/77967aaa656e71e612eaf3ef2b6ec9c27242eb64))


### Bug Fixes

* 🐛change attachment for new product files ([3c05038](https://github.com/hks2002/sage-assistant-server/commit/3c05038226b8abc686d6c380961304aceb767b48))
* 🐛china ip range changed ([4173bb6](https://github.com/hks2002/sage-assistant-server/commit/4173bb6e6c90b9c12b6cdb18df9be2b57d9590e4))
* 🐛DateTo add 23:59:59 ([e7709e3](https://github.com/hks2002/sage-assistant-server/commit/e7709e3f21bcfb0c629801324e2de35aa9e157e0))
* 🐛fix empty ori project no link in purchase ([ea2db6e](https://github.com/hks2002/sage-assistant-server/commit/ea2db6e823cca9eae2415730107b631bdee8959c))
* 🐛fix sql bug ([20682dd](https://github.com/hks2002/sage-assistant-server/commit/20682dd55d15ca29954e7d5d54d55622019924c2))
* 🐛fix upload file bugs ([597b036](https://github.com/hks2002/sage-assistant-server/commit/597b0364f5bff4c3494d97d722bdbcac29fbe38d))
* 🐛setScale rounding ([ae6c8a8](https://github.com/hks2002/sage-assistant-server/commit/ae6c8a8f1f44ef1cc1aa5583d494f170f41f8db8))
* 🐛to solve tiff files problem ([dc23f9f](https://github.com/hks2002/sage-assistant-server/commit/dc23f9fd26f50098983921a902ddb0c265491b37))


### Performance Improvements

* 🚀rewrite sql for suspect duplicate ([e522ee1](https://github.com/hks2002/sage-assistant-server/commit/e522ee13f825d05f253e076808c25e3c1ed3ffdc))


### Documentation

* 📚update readme ([7ae4878](https://github.com/hks2002/sage-assistant-server/commit/7ae4878f1abc8261bb18e64de73239eda9f9eea0))

## 1.0.0 (2024-05-25)


### ⚠ BREAKING CHANGES

* 📦new project

### Features

* ✨add %% search for customer supplier ([af865e0](https://github.com/hks2002/sage-assistant-server/commit/af865e023b222c5d389df6b4f81e019720cf4051))
* ✨add attachment for China server ([36da5b8](https://github.com/hks2002/sage-assistant-server/commit/36da5b89b3970d7963bd94ac20439fadf97eb465))
* ✨add duplicated PO function ([fc5522d](https://github.com/hks2002/sage-assistant-server/commit/fc5522de14680a152202efd62da1169e2c1eeff0))
* ✨add duplicated PO function ([4628872](https://github.com/hks2002/sage-assistant-server/commit/4628872533218e954b37c797560641c65fb4f3a3))
* ✨add duplicated PO RA fun ([5d388b5](https://github.com/hks2002/sage-assistant-server/commit/5d388b5d353837c926aee15f609f634bb9ceb56a))
* ✨add link items ([2ced9d3](https://github.com/hks2002/sage-assistant-server/commit/2ced9d36613fe437d5de86f3662f63be935e6829))
* ✨add pn cost for purchase pn ([ed0c045](https://github.com/hks2002/sage-assistant-server/commit/ed0c045724324917c417eb5ca47eef598794d1a8))
* ✨add projectNO filter for tracking ([0930212](https://github.com/hks2002/sage-assistant-server/commit/093021225406ea88a247575598091f1b421b7410))
* ✨attachment result cache ([a7bdf0d](https://github.com/hks2002/sage-assistant-server/commit/a7bdf0d36ee1700eae2ad0406c45a48c7bbfa808))
* ✨attachment result cache ([505ca31](https://github.com/hks2002/sage-assistant-server/commit/505ca3105623875e74181bd1f40bbba5e8642274))
* ✨PNOGSEM Inventory Info ([2a82065](https://github.com/hks2002/sage-assistant-server/commit/2a82065c7dcb983edaa203902dea02e9216f51ed))
* add h2 db support ([6f99fe5](https://github.com/hks2002/sage-assistant-server/commit/6f99fe5517fb1f0dabc276018cbf4dde5ae1631d))
* add order type fileter ([a948779](https://github.com/hks2002/sage-assistant-server/commit/a948779f35330144c507bb639c639338e314cc03))
* add status tracking ([4f7ac93](https://github.com/hks2002/sage-assistant-server/commit/4f7ac936307b5f460dbb08185e8d1477b0686abb))
* change currency from web to sage ([d0858ee](https://github.com/hks2002/sage-assistant-server/commit/d0858ee1ac6b08f705ac493566439dffdff6b5e6))
* change for new web project ([3e5f634](https://github.com/hks2002/sage-assistant-server/commit/3e5f6342296a8cd27c845160bdbb83d62ac3901d))
* common update ([21cc42c](https://github.com/hks2002/sage-assistant-server/commit/21cc42ca6def4a71d2d5c390721a615a9e185394))
* update fastjson to 1.2.83 ([735914b](https://github.com/hks2002/sage-assistant-server/commit/735914b2395ea011d827d5686edcd706fdcb78ba))
* use data from sage for tracking ([5f413cb](https://github.com/hks2002/sage-assistant-server/commit/5f413cb42131877b1d6078754abd0b67d5da877a))


### Bug Fixes

* 🐛china ip range changed ([4173bb6](https://github.com/hks2002/sage-assistant-server/commit/4173bb6e6c90b9c12b6cdb18df9be2b57d9590e4))
* 🐛DateTo add 23:59:59 ([e7709e3](https://github.com/hks2002/sage-assistant-server/commit/e7709e3f21bcfb0c629801324e2de35aa9e157e0))
* 🐛field name ([bd387b8](https://github.com/hks2002/sage-assistant-server/commit/bd387b8fd1a345fe989dd2fc0f8d26325066ba3e))
* 🐛fix analyses bugs ([4b6b8fe](https://github.com/hks2002/sage-assistant-server/commit/4b6b8febd8989a46fe2d052055eb40edf8171a7c))
* 🐛fix analyses sql error ([e4937dc](https://github.com/hks2002/sage-assistant-server/commit/e4937dcf73ef10d72d912128d0f3a70f1cb29e7e))
* 🐛fix cost bugs ([3528613](https://github.com/hks2002/sage-assistant-server/commit/3528613a811a3a66cc002f4bc4814b5359a0cc6a))
* 🐛fix duplicated po ([a14f56d](https://github.com/hks2002/sage-assistant-server/commit/a14f56dd883297c408983662100b42e5323271f3))
* 🐛fix duplicated po ([ed402bd](https://github.com/hks2002/sage-assistant-server/commit/ed402bd79d77e3aa1ef0d6abe72ca86c7650d38f))
* 🐛fix duplicated po ([e2b3f70](https://github.com/hks2002/sage-assistant-server/commit/e2b3f70c84d576227b2703b2290344a7a8af2866))
* 🐛fix empty ori project no link in purchase ([ea2db6e](https://github.com/hks2002/sage-assistant-server/commit/ea2db6e823cca9eae2415730107b631bdee8959c))
* 🐛fix invoice pay ([f2e6a6c](https://github.com/hks2002/sage-assistant-server/commit/f2e6a6c02a93f31916eda82947aafc26e0f93ebe))
* 🐛fix invoice pay mapper error ([e7a5b90](https://github.com/hks2002/sage-assistant-server/commit/e7a5b902792b133571d244dc4586cb64b9a6c56e))
* 🐛fix invoice pay sql bugs ([638ceae](https://github.com/hks2002/sage-assistant-server/commit/638ceaecfcd83037a62c7e4352687ffaefafa66d))
* 🐛fix open sales items bug ([297b678](https://github.com/hks2002/sage-assistant-server/commit/297b678ac9bfdcf5be5556051d9d30c7c81cc124))
* 🐛fix pn cost sql text error ([fade4d1](https://github.com/hks2002/sage-assistant-server/commit/fade4d136b4924ae1bb8cf16ae0a7854ec8d74d9))
* 🐛fix srvdata url link ([91ea9ea](https://github.com/hks2002/sage-assistant-server/commit/91ea9ea611e4c194d0bd064dca031628e12d5e07))
* 🐛fix string converter quotation bug ([a92f711](https://github.com/hks2002/sage-assistant-server/commit/a92f711e124b538e9df8397b5320c13a89bd002c))
* 🐛fix version error ([ba99c4a](https://github.com/hks2002/sage-assistant-server/commit/ba99c4aad4db6d8e4c7c9d60461e21baa40a49fb))
* 🐛pn end with _- ([fff06be](https://github.com/hks2002/sage-assistant-server/commit/fff06beacf9f906684deb0d29b522eecee16c7c9))
* 🐛project ori field sql empty error ([4266107](https://github.com/hks2002/sage-assistant-server/commit/4266107680938605cce94696d190faa022cef776))
* 🐛rename dir dirty data function name ([96c75c6](https://github.com/hks2002/sage-assistant-server/commit/96c75c6a6fafdc2290e0cbea88ffe6461a010778))


### Code Refactoring

* 📦new project ([57fed8f](https://github.com/hks2002/sage-assistant-server/commit/57fed8f087f0686ee9e6d1d7a70108a0c1ce595f))

## [4.0.0](https://github.com/hks2002/sage-assistant-server/compare/v3.2.0...v4.0.0) (2023-12-13)


### ⚠ BREAKING CHANGES

* 📦new project

### Features

* ✨add %% search for customer supplier ([ab7121b](https://github.com/hks2002/sage-assistant-server/commit/ab7121ba3450d6a0eb9929507c65d061a2cf5986))
* ✨add attachment for China server ([36da5b8](https://github.com/hks2002/sage-assistant-server/commit/36da5b89b3970d7963bd94ac20439fadf97eb465))
* ✨add duplicated PO function ([275e4e5](https://github.com/hks2002/sage-assistant-server/commit/275e4e5edcf6e04d301755352f4c8c2c3baa2078))
* ✨add duplicated PO function ([a169c96](https://github.com/hks2002/sage-assistant-server/commit/a169c965b5237e3d123de0530c49f774a574ac49))
* ✨add duplicated PO RA fun ([f5db48e](https://github.com/hks2002/sage-assistant-server/commit/f5db48e7767dbd823ec6b729072d1c460b566832))
* ✨add link items ([456aa4a](https://github.com/hks2002/sage-assistant-server/commit/456aa4a1eadab408e39d3be7433d632248139727))
* ✨add pn cost for purchase pn ([ed0c045](https://github.com/hks2002/sage-assistant-server/commit/ed0c045724324917c417eb5ca47eef598794d1a8))
* ✨add projectNO filter for tracking ([74c5a44](https://github.com/hks2002/sage-assistant-server/commit/74c5a447fb4f119e67d70ba765cf1d2e364202b0))
* ✨attachment result cache ([f31139f](https://github.com/hks2002/sage-assistant-server/commit/f31139f24f99b3a4125bf6f4ccc5f0cbb1d3e387))
* ✨attachment result cache ([38b3440](https://github.com/hks2002/sage-assistant-server/commit/38b34404c4862e3f65a7c2040a6648b2e376fa0e))
* add h2 db support ([6f99fe5](https://github.com/hks2002/sage-assistant-server/commit/6f99fe5517fb1f0dabc276018cbf4dde5ae1631d))
* add order type fileter ([a948779](https://github.com/hks2002/sage-assistant-server/commit/a948779f35330144c507bb639c639338e314cc03))
* add status tracking ([4f7ac93](https://github.com/hks2002/sage-assistant-server/commit/4f7ac936307b5f460dbb08185e8d1477b0686abb))
* change currency from web to sage ([d0858ee](https://github.com/hks2002/sage-assistant-server/commit/d0858ee1ac6b08f705ac493566439dffdff6b5e6))
* change for new web project ([3e5f634](https://github.com/hks2002/sage-assistant-server/commit/3e5f6342296a8cd27c845160bdbb83d62ac3901d))
* common update ([21cc42c](https://github.com/hks2002/sage-assistant-server/commit/21cc42ca6def4a71d2d5c390721a615a9e185394))
* update fastjson to 1.2.83 ([735914b](https://github.com/hks2002/sage-assistant-server/commit/735914b2395ea011d827d5686edcd706fdcb78ba))
* use data from sage for tracking ([5f413cb](https://github.com/hks2002/sage-assistant-server/commit/5f413cb42131877b1d6078754abd0b67d5da877a))


### Bug Fixes

* 🐛field name ([bd387b8](https://github.com/hks2002/sage-assistant-server/commit/bd387b8fd1a345fe989dd2fc0f8d26325066ba3e))
* 🐛fix analyses bugs ([4b6b8fe](https://github.com/hks2002/sage-assistant-server/commit/4b6b8febd8989a46fe2d052055eb40edf8171a7c))
* 🐛fix analyses sql error ([fc48bab](https://github.com/hks2002/sage-assistant-server/commit/fc48bab569cbc01326de52c165160fb807399a2c))
* 🐛fix cost bugs ([af50724](https://github.com/hks2002/sage-assistant-server/commit/af507242ce1d6132faaaae79de2e37025d5c9baf))
* 🐛fix duplicated po ([2983b26](https://github.com/hks2002/sage-assistant-server/commit/2983b2685eb66d386d4cfb152574455882c0cd1f))
* 🐛fix duplicated po ([0c7a1e0](https://github.com/hks2002/sage-assistant-server/commit/0c7a1e0443b0d2ba23edf0e88bc90b2728cc93ac))
* 🐛fix duplicated po ([f3469ac](https://github.com/hks2002/sage-assistant-server/commit/f3469ac1367e6fb0bb604634a90bc3292afb5b1b))
* 🐛fix invoice pay ([f9bf374](https://github.com/hks2002/sage-assistant-server/commit/f9bf37463c9bae36ce4345a68426abd5bed5c4c1))
* 🐛fix invoice pay mapper error ([868ec75](https://github.com/hks2002/sage-assistant-server/commit/868ec7585c4facef26d3ac65acac6190822cf2ed))
* 🐛fix invoice pay sql bugs ([bab3f57](https://github.com/hks2002/sage-assistant-server/commit/bab3f57c0d9444c550184837c411d89c4530ce7f))
* 🐛fix open sales items bug ([6ba5825](https://github.com/hks2002/sage-assistant-server/commit/6ba5825d4584a82e18e63e099e2a1a5732332d4b))
* 🐛fix pn cost sql text error ([a15ee4b](https://github.com/hks2002/sage-assistant-server/commit/a15ee4b3c23a021b9fb9426baf0a303cca9419e0))
* 🐛fix srvdata url link ([26752f0](https://github.com/hks2002/sage-assistant-server/commit/26752f05b1d9d28a02c646f15acd69263dad398e))
* 🐛fix string converter quotation bug ([5eec16a](https://github.com/hks2002/sage-assistant-server/commit/5eec16adbb779044a90bf72a7209931e42604401))
* 🐛fix version error ([6687f8c](https://github.com/hks2002/sage-assistant-server/commit/6687f8c90a4cbfea3a2fe7d1a963889c5ffd33ba))
* 🐛pn end with _- ([63acc65](https://github.com/hks2002/sage-assistant-server/commit/63acc65cd1b8f62afa6aadb09a6ca6200ee9fe44))
* 🐛project ori field sql empty error ([313a1e1](https://github.com/hks2002/sage-assistant-server/commit/313a1e1eab856682fecce4fbada01a54a3388692))
* 🐛rename dir dirty data function name ([16a3ac6](https://github.com/hks2002/sage-assistant-server/commit/16a3ac68200c5cd73893f4aef1afa7fe86bc1ac0))


### Code Refactoring

* 📦new project ([57fed8f](https://github.com/hks2002/sage-assistant-server/commit/57fed8f087f0686ee9e6d1d7a70108a0c1ce595f))

## [3.2.0](https://github.com/hks2002/sage-assistant-server/compare/v3.1.1...v3.2.0) (2023-11-16)


### Features

* ✨add duplicated PO function ([275e4e5](https://github.com/hks2002/sage-assistant-server/commit/275e4e5edcf6e04d301755352f4c8c2c3baa2078))
* ✨add duplicated PO function ([a169c96](https://github.com/hks2002/sage-assistant-server/commit/a169c965b5237e3d123de0530c49f774a574ac49))
* ✨add duplicated PO RA fun ([f5db48e](https://github.com/hks2002/sage-assistant-server/commit/f5db48e7767dbd823ec6b729072d1c460b566832))
* ✨add projectNO filter for tracking ([74c5a44](https://github.com/hks2002/sage-assistant-server/commit/74c5a447fb4f119e67d70ba765cf1d2e364202b0))
* ✨attachment result cache ([f31139f](https://github.com/hks2002/sage-assistant-server/commit/f31139f24f99b3a4125bf6f4ccc5f0cbb1d3e387))
* ✨attachment result cache ([38b3440](https://github.com/hks2002/sage-assistant-server/commit/38b34404c4862e3f65a7c2040a6648b2e376fa0e))


### Bug Fixes

* 🐛fix duplicated po ([0c7a1e0](https://github.com/hks2002/sage-assistant-server/commit/0c7a1e0443b0d2ba23edf0e88bc90b2728cc93ac))
* 🐛fix duplicated po ([f3469ac](https://github.com/hks2002/sage-assistant-server/commit/f3469ac1367e6fb0bb604634a90bc3292afb5b1b))
* 🐛fix srvdata url link ([26752f0](https://github.com/hks2002/sage-assistant-server/commit/26752f05b1d9d28a02c646f15acd69263dad398e))
* 🐛fix string converter quotation bug ([5eec16a](https://github.com/hks2002/sage-assistant-server/commit/5eec16adbb779044a90bf72a7209931e42604401))
* 🐛pn end with _- ([63acc65](https://github.com/hks2002/sage-assistant-server/commit/63acc65cd1b8f62afa6aadb09a6ca6200ee9fe44))
* 🐛project ori field sql empty error ([313a1e1](https://github.com/hks2002/sage-assistant-server/commit/313a1e1eab856682fecce4fbada01a54a3388692))

## [3.1.1](https://github.com/hks2002/sage-assistant-server/compare/v3.1.0...v3.1.1) (2023-11-08)


### Bug Fixes

* 🐛fix pn cost sql text error ([a15ee4b](https://github.com/hks2002/sage-assistant-server/commit/a15ee4b3c23a021b9fb9426baf0a303cca9419e0))
* 🐛fix version error ([6687f8c](https://github.com/hks2002/sage-assistant-server/commit/6687f8c90a4cbfea3a2fe7d1a963889c5ffd33ba))

## 1.0.0 (2023-11-08)


### ⚠ BREAKING CHANGES

* 📦new project

### Features

* ✨add attachment for China server ([36da5b8](https://github.com/hks2002/sage-assistant-server/commit/36da5b89b3970d7963bd94ac20439fadf97eb465))
* ✨add pn cost for purchase pn ([ed0c045](https://github.com/hks2002/sage-assistant-server/commit/ed0c045724324917c417eb5ca47eef598794d1a8))
* add h2 db support ([6f99fe5](https://github.com/hks2002/sage-assistant-server/commit/6f99fe5517fb1f0dabc276018cbf4dde5ae1631d))
* add order type fileter ([a948779](https://github.com/hks2002/sage-assistant-server/commit/a948779f35330144c507bb639c639338e314cc03))
* add status tracking ([4f7ac93](https://github.com/hks2002/sage-assistant-server/commit/4f7ac936307b5f460dbb08185e8d1477b0686abb))
* change currency from web to sage ([d0858ee](https://github.com/hks2002/sage-assistant-server/commit/d0858ee1ac6b08f705ac493566439dffdff6b5e6))
* change for new web project ([3e5f634](https://github.com/hks2002/sage-assistant-server/commit/3e5f6342296a8cd27c845160bdbb83d62ac3901d))
* common update ([21cc42c](https://github.com/hks2002/sage-assistant-server/commit/21cc42ca6def4a71d2d5c390721a615a9e185394))
* update fastjson to 1.2.83 ([735914b](https://github.com/hks2002/sage-assistant-server/commit/735914b2395ea011d827d5686edcd706fdcb78ba))
* use data from sage for tracking ([5f413cb](https://github.com/hks2002/sage-assistant-server/commit/5f413cb42131877b1d6078754abd0b67d5da877a))


### Bug Fixes

* 🐛field name ([bd387b8](https://github.com/hks2002/sage-assistant-server/commit/bd387b8fd1a345fe989dd2fc0f8d26325066ba3e))
* 🐛fix analyses bugs ([4b6b8fe](https://github.com/hks2002/sage-assistant-server/commit/4b6b8febd8989a46fe2d052055eb40edf8171a7c))


### Code Refactoring

* 📦new project ([57fed8f](https://github.com/hks2002/sage-assistant-server/commit/57fed8f087f0686ee9e6d1d7a70108a0c1ce595f))
