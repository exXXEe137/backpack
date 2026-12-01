package com.exxxee.backpack.client;

import com.exxxee.backpack.client.network.ClientNetWorking;
import net.fabricmc.api.ClientModInitializer;


public class ExxxeeBackpackClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientNetWorking.register();
	}
}
