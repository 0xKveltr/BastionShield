plugins {
    application
}

application {
    mainClass.set("org.bagel.bastionshield.bootstrap.BastionBootstrap")
}

dependencies {
    implementation(project(":bastion-core"))
    implementation(project(":bastion-network"))
    implementation(project(":bastion-protocol"))
    implementation(project(":bastion-security"))
}
