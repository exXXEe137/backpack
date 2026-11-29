package com.exxxee.backpack.client;

import net.fabricmc.api.ClientModInitializer;
import com.exxxee.backpack.client.network.ClientNetWorking;


public class ExxxeeBackpackClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientNetWorking.register();
	}
}
